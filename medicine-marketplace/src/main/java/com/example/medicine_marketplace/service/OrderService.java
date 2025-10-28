package com.example.medicine_marketplace.service;

import com.example.medicine_marketplace.dto.SuggestionDTO;
import com.example.medicine_marketplace.dto.SuggestionDTO.ItemBreakdown;
import com.example.medicine_marketplace.dto.SuggestionDTO.SellerBreakdown;
import com.example.medicine_marketplace.dto.OrderRequest;
import com.example.medicine_marketplace.entity.*;
import com.example.medicine_marketplace.repository.ListingRepository;
import com.example.medicine_marketplace.repository.OrderRepository;
import com.example.medicine_marketplace.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${app.serviceCharge:50.0}")
    private double serviceChargePerSeller;

    @Transactional
    public List<Order> placeOrder(OrderRequest orderRequest, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Logged-in user not found."));

        Long suggestedSellerId = orderRequest.getSuggestedSellerId();
        List<Order> createdOrders = new ArrayList<>();

        // CASE A: single-seller (user chose suggestedSellerId)
        if (suggestedSellerId != null) {
            // fetch required listings for medicines, then filter to suggested seller
            List<Long> medicineIds = orderRequest.getItems().stream()
                    .map(OrderRequest.OrderItemRequest::getMedicineId)
                    .toList();

            List<Listing> sellerListings = listingRepository.findByMedicineIdIn(medicineIds)
                    .stream()
                    .filter(l -> l.getSeller().getId().equals(suggestedSellerId))
                    .toList();

            Order order = new Order();
            order.setUser(user);
            order.setOrderDate(LocalDateTime.now());
            order.setStatus("PENDING");

            List<OrderItem> items = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;

            for (OrderRequest.OrderItemRequest itemReq : orderRequest.getItems()) {
                Listing listing = sellerListings.stream()
                        .filter(l -> l.getMedicine().getId().equals(itemReq.getMedicineId()))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("Seller doesn't have medicine ID: " + itemReq.getMedicineId()));

                if (listing.getStock() < itemReq.getQuantity()) {
                    throw new RuntimeException("Not enough stock for " + listing.getMedicine().getName());
                }

                listing.setStock(listing.getStock() - itemReq.getQuantity());

                OrderItem oi = new OrderItem();
                oi.setOrder(order);
                oi.setListing(listing);
                oi.setQuantity(itemReq.getQuantity());
                oi.setPrice(listing.getPrice());
                items.add(oi);

                total = total.add(listing.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
            }

            // add one service charge for consolidated order
            total = total.add(BigDecimal.valueOf(serviceChargePerSeller));

            order.setItems(items);
            order.setTotalAmount(total);
            orderRepository.save(order);
            createdOrders.add(order);
            return createdOrders;
        }


        Map<Long, List<OrderRequest.OrderItemRequest>> sellerToItems = orderRequest.getItems()
                .stream()
                .collect(Collectors.groupingBy(item -> {
                    Listing listing = listingRepository.findById(item.getListingId())
                            .orElseThrow(() -> new RuntimeException("Listing not found: " + item.getListingId()));
                    return listing.getSeller().getId();
                }));

        for (Map.Entry<Long, List<OrderRequest.OrderItemRequest>> entry : sellerToItems.entrySet()) {
            Long sellerId = entry.getKey();
            List<OrderRequest.OrderItemRequest> sellerItems = entry.getValue();

            Order order = new Order();
            order.setUser(user);
            order.setOrderDate(LocalDateTime.now());
            order.setStatus("PENDING");

            List<OrderItem> orderItems = new ArrayList<>();
            BigDecimal total = BigDecimal.ZERO;

            for (OrderRequest.OrderItemRequest itemReq : sellerItems) {
                Listing listing = listingRepository.findById(itemReq.getListingId())
                        .orElseThrow(() -> new RuntimeException("Listing not found: " + itemReq.getListingId()));

                if (listing.getStock() < itemReq.getQuantity()) {
                    throw new RuntimeException("Not enough stock for " + listing.getMedicine().getName());
                }

                listing.setStock(listing.getStock() - itemReq.getQuantity());

                OrderItem oi = new OrderItem();
                oi.setOrder(order);
                oi.setListing(listing);
                oi.setQuantity(itemReq.getQuantity());
                oi.setPrice(listing.getPrice());
                orderItems.add(oi);

                total = total.add(listing.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
            }

            // add per-seller service charge
            total = total.add(BigDecimal.valueOf(serviceChargePerSeller));

            order.setItems(orderItems);
            order.setTotalAmount(total);
            orderRepository.save(order);
            createdOrders.add(order);
        }

        return createdOrders;
    }

    public SuggestionDTO suggestSingleSellerOption(OrderRequest orderRequest) {
        List<OrderRequest.OrderItemRequest> items = orderRequest.getItems();
        if (items == null || items.isEmpty()) return new SuggestionDTO();

        // 1) determine sellers that already appear in cart (so suggestions limited to these)
        Set<Long> cartSellerIds = items.stream()
                .map(item -> {
                    Listing l = listingRepository.findById(item.getListingId())
                            .orElseThrow(() -> new RuntimeException("Listing not found: " + item.getListingId()));
                    return l.getSeller().getId();
                })
                .collect(Collectors.toSet());

        // 2) fetch all listings for required medicine ids, but keep only those from cart sellers
        List<Long> medicineIds = items.stream().map(OrderRequest.OrderItemRequest::getMedicineId).distinct().toList();

        List<Listing> relevantListings = listingRepository.findByMedicineIdIn(medicineIds)
                .stream()
                .filter(l -> cartSellerIds.contains(l.getSeller().getId()))
                .toList();

        // 3) compute current grand total based on user's selected listingIds (multi-seller)
        double currentItemsTotal = 0.0;
        Set<Long> distinctSellerIds = new HashSet<>();
        for (OrderRequest.OrderItemRequest item : items) {
            Listing l = listingRepository.findById(item.getListingId())
                    .orElseThrow(() -> new RuntimeException("Listing not found: " + item.getListingId()));
            currentItemsTotal += l.getPrice().doubleValue() * item.getQuantity();
            distinctSellerIds.add(l.getSeller().getId());
        }
        double currentGrandTotal = currentItemsTotal + serviceChargePerSeller * distinctSellerIds.size();


        Map<Long, Map<Long, Listing>> sellerToMedMap = new HashMap<>();
        for (Listing l : relevantListings) {
            sellerToMedMap.computeIfAbsent(l.getSeller().getId(), k -> new HashMap<>())
                    .merge(l.getMedicine().getId(), l, (a, b) -> a.getPrice().compareTo(b.getPrice()) < 0 ? a : b);
        }


        List<SellerOption> fullOptions = new ArrayList<>(); // sellers who have ALL medicines
        List<SellerBreakdown> allSellerBreakdowns = new ArrayList<>();

        for (Map.Entry<Long, Map<Long, Listing>> entry : sellerToMedMap.entrySet()) {
            Long sellerId = entry.getKey();
            Map<Long, Listing> meds = entry.getValue();

            double itemsTotal = 0.0;
            List<ItemBreakdown> breakdown = new ArrayList<>();

            for (OrderRequest.OrderItemRequest item : items) {
                Listing found = meds.get(item.getMedicineId());
                if (found == null) continue; // seller doesn't have this medicine -> skip (partial allowed)

                double subtotal = found.getPrice().doubleValue() * item.getQuantity();
                itemsTotal += subtotal;

                ItemBreakdown ib = new ItemBreakdown();
                ib.setMedicineId(found.getMedicine().getId());
                ib.setMedicineName(found.getMedicine().getName());
                ib.setQuantity(item.getQuantity());
                ib.setUnitPrice(found.getPrice().doubleValue());
                ib.setSubtotal(subtotal);
                breakdown.add(ib);
            }

            if (!breakdown.isEmpty()) {
                double grandTotal = itemsTotal + serviceChargePerSeller;

                SellerBreakdown sb = new SellerBreakdown();
                sb.setSellerId(sellerId);
                sb.setSellerName(meds.values().iterator().next().getSeller().getName());
                sb.setTotal(grandTotal);
                sb.setBreakdown(breakdown);
                allSellerBreakdowns.add(sb);

                // check if this seller has ALL cart medicines
                boolean hasAll = items.stream().allMatch(i -> meds.containsKey(i.getMedicineId()) && meds.get(i.getMedicineId()).getStock() >= i.getQuantity());
                if (hasAll) {
                    SellerOption so = new SellerOption();
                    so.sellerId = sellerId;
                    so.sellerName = sb.getSellerName();
                    so.itemsTotal = itemsTotal;
                    so.grandTotal = grandTotal;
                    so.breakdown = breakdown;
                    fullOptions.add(so);
                }
            }
        }


        SuggestionDTO dto = new SuggestionDTO();
        dto.setCurrentGrandTotal(currentGrandTotal);
        dto.setAllSellerOptions(allSellerBreakdowns);

        if (fullOptions.isEmpty()) {
            dto.setSuggestionAvailable(false);
            dto.setMessage("No single seller has all selected medicines.");
            return dto;
        }


        fullOptions.sort(Comparator.comparingDouble(o -> o.grandTotal));
        SellerOption best = fullOptions.get(0);

        if (best.grandTotal < currentGrandTotal) {
            dto.setSuggestionAvailable(true);
            dto.setSuggestedGrandTotal(best.grandTotal);
            dto.setSaving(currentGrandTotal - best.grandTotal);
            dto.setSuggestedSellerId(best.sellerId);
            dto.setSuggestedSellerName(best.sellerName);
            dto.setSuggestedBreakdown(best.breakdown);
            dto.setMessage("You can save ₹" + dto.getSaving() + " by buying all medicines from " + best.sellerName + "!");
        } else {
            dto.setSuggestionAvailable(false);
            dto.setMessage("No cheaper single-seller option available.");
        }

        return dto;
    }


    private static class SellerOption {
        Long sellerId;
        String sellerName;
        double itemsTotal;
        double grandTotal;
        List<ItemBreakdown> breakdown;
    }
}
