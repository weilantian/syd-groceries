import React, { Component } from "react";
import { withRouter } from "../common/with-router";
import AuthService from "../services/auth.service";
import ProductService from "../services/product.service";
import OrderService from "../services/order.service";
import { Form, Navigate } from "react-router-dom";

class Store extends Component {
  constructor(props) {
    super(props);
    this.state = {
      username: "",
      products: [],
      currentProduct: null,
      cart: null,
      currentQuantity: 0,
      currentIndex: -1,
      message: "",
      authenticated: true,
    };

    this.setActiveProduct = this.setActiveProduct.bind(this);
    this.addProduct = this.addProduct.bind(this);
    this.onChangeQuantity = this.onChangeQuantity.bind(this);
    this.confirm = this.confirm.bind(this);
  }

  componentDidMount() {
    if (!localStorage.getItem("user")) {
      this.setState({
        authenticated: false,
      });
      this.props.router.navigate("/register");
      return;
    }

    AuthService.getInfo().then((response) => {
      this.setState({
        username: response.data.username,
      });
    });

    ProductService.getAllProducts().then((response) => {
      this.setState({
        products: response.data,
      });
    });
  }

  setActiveProduct(product, index) {
    this.setState({
      currentProduct: product,
      currentIndex: index,
    });
  }

  addProduct() {
    this.setState({
      cart: this.state.currentProduct,
    });
  }

  onChangeQuantity(e) {
    this.setState({
      currentQuantity: e.target.value,
    });
  }

  async confirm(e) {
    try {
      e.preventDefault();
      const { cart, currentQuantity } = this.state;
      const response = await OrderService.newOrder(cart.id, currentQuantity);
      const orderId = response.data.orderId;
      this.props.router.navigate(`/order/${orderId}`);
    } catch (error) {
      console.log(error);
      this.setState({
        message: error.message,
      });
    }
  }

  render() {
    const {
      products,
      currentProduct,
      currentIndex,
      cart,
      currentQuantity,
      authenticated,
    } = this.state;

    return (
      <div className="list row">
        {!authenticated && <Navigate to="/register" />}

        <div className="col-md-4">
          <h4>Store List</h4>
          <ul className="list-group">
            {products &&
              products.map((product, index) => (
                <li
                  className={
                    "list-group-item " +
                    (index === currentIndex ? "active" : "")
                  }
                  onClick={() => this.setActiveProduct(product, index)}
                  key={index}
                >
                  {product.name}
                </li>
              ))}
          </ul>
        </div>

        <div className="col-md-4">
          {currentProduct ? (
            <div>
              <h4>Product</h4>
              <div>
                <label>
                  <strong>Name:</strong>
                </label>{" "}
                {currentProduct.name}
              </div>
              <div>
                <label>
                  <strong>Description:</strong>
                </label>{" "}
                {currentProduct.description}
              </div>

              <div>
                <label>
                  <strong>Price:</strong>
                </label>{" "}
                {currentProduct.price}
              </div>

              <button
                type="submit"
                className="btn btn-outline-secondary"
                onClick={this.addProduct}
              >
                Add to Cart
              </button>
            </div>
          ) : (
            <div>
              <br />
              <p>Please click on an product from the list.</p>
            </div>
          )}
        </div>

        <div className="col-md-4">
          {cart && (
            <div>
              <h4>Cart</h4>
              <div>
                <label>
                  <strong>Name:</strong>
                </label>{" "}
                {cart.name}
              </div>
              <div>
                <label>
                  <strong>Description:</strong>
                </label>{" "}
                {cart.description}
              </div>

              <div>
                <label>
                  <strong>Price:</strong>
                </label>{" "}
                {cart.price}
              </div>

              <form>
                <div className="form-group">
                  <label htmlFor="description">Quantity</label>
                  <input
                    type="number"
                    className="form-control"
                    id="quantity"
                    value={currentQuantity}
                    onChange={this.onChangeQuantity}
                  />
                </div>
              </form>

              <button
                type="submit"
                className="m-3 btn btn-sm btn-danger"
                value={currentIndex}
                onClick={this.confirm}
              >
                Confirm
              </button>
            </div>
          )}
        </div>
      </div>
    );
  }
}

export default withRouter(Store);
