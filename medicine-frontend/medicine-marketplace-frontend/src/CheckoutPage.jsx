import React, { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import axios from "axios";
import "bootstrap/dist/css/bootstrap.min.css";

export default function CheckoutPage() {
  const { state } = useLocation();
  const navigate = useNavigate();
  const cart = state?.cart || [];
  const [loading, setLoading] = useState(false);
  const [suggestion, setSuggestion] = useState(null);

  const SERVICE_CHARGE = 50;

  // totals
  const currentItemsTotal = cart.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const distinctSellerCount = new Set(cart.map(i => i.seller?.id)).size;
  const serviceChargeTotal = SERVICE_CHARGE * distinctSellerCount;
  const currentGrandTotal = currentItemsTotal + serviceChargeTotal;

  const buildOrderItems = () => cart.map(item => ({
    listingId: item.id,
    medicineId: item.medicine?.id,
    quantity: item.quantity
  }));

  // check suggestions
  const handleCheckSuggestion = async () => {
    try {
      const token = localStorage.getItem("token");
      if (!token) {
        alert("⚠️ Please login first!");
        navigate("/login");
        return;
      }
      setLoading(true);

      const res = await axios.post(
        "http://localhost:8080/api/orders/preview-suggestion",
        { items: buildOrderItems() },
        { headers: { Authorization: `Bearer ${token}` } }
      );

      const data = res.data;
      // normalize fields
      setSuggestion({
        ...data,
        allSellerOptions: data.allSellerOptions || [],
        suggestedBreakdown: data.suggestedBreakdown || []
      });
    } catch (err) {
      console.error(err);
      alert("Failed to check suggestion");
    } finally {
      setLoading(false);
    }
  };

  // place order: if useSuggested true, pass suggestedSellerId to create single consolidated order
  const handlePlaceOrder = async (useSuggested = false, suggestedSellerId = null) => {
    try {
      const token = localStorage.getItem("token");
      if (!token) {
        alert("⚠️ Please login first!");
        navigate("/login");
        return;
      }
      setLoading(true);
      const payload = {
        items: buildOrderItems(),
        suggestedSellerId: useSuggested ? suggestedSellerId : null
      };
      const res = await axios.post("http://localhost:8080/api/orders", payload, {
        headers: { Authorization: `Bearer ${token}` }
      });

      alert("✅ Order placed successfully!");
      console.log("Order response:", res.data);
      navigate("/");
    } catch (err) {
      console.error(err);
      alert("❌ Failed to place order.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container my-5">
      <h2 className="mb-4">🧾 Checkout</h2>

      <div className="d-flex gap-4 flex-wrap">
        {/* Current Cart */}
        <div className="card" style={{ width: 520 }}>
          <div className="card-header bg-primary text-white">🛍️ Your Current Cart</div>
          <div className="card-body">
            <table className="table table-striped">
              <thead>
                <tr>
                  <th>Medicine</th>
                  <th>Seller</th>
                  <th>Qty</th>
                  <th>Price</th>
                  <th>Subtotal</th>
                </tr>
              </thead>
              <tbody>
                {cart.map(item => (
                  <tr key={item.id}>
                    <td>{item.medicine?.name}</td>
                    <td>{item.seller?.name}</td>
                    <td>{item.quantity}</td>
                    <td>₹{item.price}</td>
                    <td>₹{(item.price * item.quantity).toFixed(2)}</td>
                  </tr>
                ))}
              </tbody>
            </table>

            <div className="mt-3">
              <div className="d-flex justify-content-between">
                <div>💰 Service Charge ({SERVICE_CHARGE} × {distinctSellerCount} sellers)</div>
                <div>₹{serviceChargeTotal.toFixed(2)}</div>
              </div>
              <h5 className="text-end mt-2">Grand Total: <strong>₹{currentGrandTotal.toFixed(2)}</strong></h5>
              <button className="btn btn-success w-100 mt-3" onClick={handleCheckSuggestion} disabled={loading}>
                {loading ? "⏳ Checking..." : "✅ Compare & Proceed"}
              </button>
            </div>
          </div>
        </div>

        {/* Suggestions / Sellers comparison */}
        {suggestion && (
          <div className="card" style={{ width: 520 }}>
            <div className="card-header bg-success text-white">💡 Suggestions & Seller Prices</div>
            <div className="card-body" style={{ maxHeight: 560, overflowY: "auto" }}>
              <div className="mb-2">
                <div>You currently pay: <strong>₹{suggestion.currentTotal?.toFixed(2) || currentGrandTotal.toFixed(2)}</strong></div>
                {suggestion.suggestedTotal && (
                  <div>Cheapest single-seller total: <strong>₹{suggestion.suggestedTotal?.toFixed(2)}</strong> (save ₹{suggestion.saving?.toFixed(2)})</div>
                )}
              </div>

              {/* list sellers (only those in cart, partial allowed) */}
              {suggestion.allSellerOptions && suggestion.allSellerOptions.length > 0 ? (
                suggestion.allSellerOptions.map(seller => (
                  <div key={seller.sellerId} className="border rounded p-3 mb-3">
                    <div className="d-flex justify-content-between">
                      <div className="fw-bold">{seller.sellerName}</div>
                      <div className="fw-bold">Total: ₹{seller.total.toFixed(2)}</div>
                    </div>

                    <table className="table table-sm mt-2">
                      <thead>
                        <tr>
                          <th>Medicine</th>
                          <th>Qty</th>
                          <th>Unit</th>
                          <th>Subtotal</th>
                        </tr>
                      </thead>
                      <tbody>
                        {seller.breakdown.map(it => (
                          <tr key={it.medicineId}>
                            <td>{it.medicineName}</td>
                            <td>{it.quantity}</td>
                            <td>₹{it.unitPrice.toFixed(2)}</td>
                            <td>₹{it.subtotal.toFixed(2)}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>

                    <div className="d-flex">
                      <button className="btn btn-outline-secondary" onClick={() => setSuggestion(null)}>Close</button>
                      <button className="btn btn-primary ms-auto" onClick={() => handlePlaceOrder(true, seller.sellerId)}>
                        ✅ Proceed to Pay (from {seller.sellerName})
                      </button>
                    </div>
                  </div>
                ))
              ) : (
                <div className="text-muted">No sellers available for these medicines.</div>
              )}

              {/* best full-seller CTA */}
              {suggestion.suggestionAvailable && suggestion.suggestedSellerName && (
                <div className="mt-2 p-2 bg-light border rounded">
                  <div className="mb-2">💡 Best full-seller: <strong>{suggestion.suggestedSellerName}</strong> — Save ₹{suggestion.saving?.toFixed(2)}</div>
                  <div className="d-flex">
                    <button className="btn btn-outline-secondary" onClick={() => setSuggestion(null)}>No thanks</button>
                    <button className="btn btn-success ms-auto" onClick={() => handlePlaceOrder(true, suggestion.suggestedSellerId)}>
                      ✅ Buy all from {suggestion.suggestedSellerName}
                    </button>
                  </div>
                </div>
              )}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
