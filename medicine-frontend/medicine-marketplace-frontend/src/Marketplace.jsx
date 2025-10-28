import React, { useState } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom";




export default function App() {
  const [query, setQuery] = useState("");
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [cart, setCart] = useState([]); // ✅ New Cart State

  const navigate = useNavigate();



  // Search Function
  const handleSearch = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");

    try {
      const response = await axios.get("http://localhost:8080/api/listings/search", {
        params: { query, page: 0, size: 10, inStock: true },
      });
      setResults(response.data.content || []);
    } catch (err) {
      setError("Failed to fetch data. Check if backend is running.");
    } finally {
      setLoading(false);
    }
  };

  // ✅ Add to Cart Function
  const addToCart = (item) => {
    // check if item already exists in cart
    const existingItem = cart.find((c) => c.id === item.id);

    if (existingItem) {
      // increase quantity
      const updatedCart = cart.map((c) =>
        c.id === item.id ? { ...c, quantity: c.quantity + 1 } : c
      );
      setCart(updatedCart);
    } else {
      // add new item
      setCart([...cart, { ...item, quantity: 1 }]);
    }
  };

  // ✅ Remove item from cart
  const removeFromCart = (id) => {
    setCart(cart.filter((c) => c.id !== id));
  };

  // ✅ Calculate total price
  const totalPrice = cart.reduce((sum, item) => sum + item.price * item.quantity, 0);

  return (
    <div className="container my-5">
      <h1 className="text-center text-primary mb-4">💊 Medicine Marketplace</h1>

      {/* 🔍 Search Bar */}
      <form className="d-flex justify-content-center mb-4" onSubmit={handleSearch}>
        <input
          type="text"
          className="form-control w-50 me-2"
          placeholder="Search medicine..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          required
        />
        <button className="btn btn-success" type="submit">
          Search
        </button>
      </form>

      {/* 🛒 Cart Summary */}
      <div className="text-end mb-3">
        <button
          className="btn btn-outline-primary position-relative"
          data-bs-toggle="modal"
          data-bs-target="#cartModal"
        >
          🛒 Cart ({cart.length})
        </button>
      </div>

      {/* 💥 Search Results */}
      {loading && <p className="text-center text-info">Loading...</p>}
      {error && <p className="text-center text-danger">{error}</p>}

      <div className="row">
        {results.map((item) => (
          <div className="col-md-4 mb-4" key={item.id}>
            <div className="card shadow-sm border-0">
              <div className="card-body">
                <h5 className="card-title text-primary">
                  {item.medicine?.name || "Unknown Medicine"}
                </h5>
                <p className="card-text mb-1">
                  <strong>Brand:</strong> {item.medicine?.brand || "N/A"}
                </p>
                <p className="card-text mb-1">
                  <strong>Seller:</strong> {item.seller?.name || "Unknown"}
                </p>
                <p className="card-text mb-1">
                  <strong>Price:</strong> ₹{item.price}
                </p>
                <button
                  className="btn btn-sm btn-outline-success mt-2"
                  onClick={() => addToCart(item)}
                >
                  ➕ Add to Cart
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* 🧺 Cart Modal */}
      <div
        className="modal fade"
        id="cartModal"
        tabIndex="-1"
        aria-labelledby="cartModalLabel"
        aria-hidden="true"
      >
        <div className="modal-dialog modal-lg">
          <div className="modal-content">
            <div className="modal-header">
              <h5 className="modal-title" id="cartModalLabel">
                🛒 Your Cart
              </h5>
              <button
                type="button"
                className="btn-close"
                data-bs-dismiss="modal"
                aria-label="Close"
              ></button>
            </div>
            <div className="modal-body">
              {cart.length === 0 ? (
                <p>Your cart is empty.</p>
              ) : (
                <table className="table">
                  <thead>
                    <tr>
                      <th>Medicine</th>
                      <th>Seller</th>
                      <th>Price</th>
                      <th>Quantity</th>
                      <th>Total</th>
                      <th></th>
                    </tr>
                  </thead>
                  <tbody>
                    {cart.map((item) => (
                      <tr key={item.id}>
                        <td>{item.medicine?.name}</td>
                        <td>{item.seller?.name}</td>
                        <td>₹{item.price}</td>
                        <td>{item.quantity}</td>
                        <td>₹{(item.price * item.quantity).toFixed(2)}</td>
                        <td>
                          <button
                            className="btn btn-sm btn-danger"
                            onClick={() => removeFromCart(item.id)}
                          >
                            ❌
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
            <div className="modal-footer">
              <h5 className="me-auto">Total: ₹{totalPrice.toFixed(2)}</h5>
              <button type="button" className="btn btn-secondary" data-bs-dismiss="modal">
                Close
              </button>
              <button  type="button"
  className="btn btn-success"
  onClick={() => navigate("/checkout", { state: { cart } })}>
                Proceed to Checkout
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
