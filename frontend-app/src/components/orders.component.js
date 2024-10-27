import React, {Component} from "react";
import AuthService from "../services/auth.service";
import {withRouter} from "../common/with-router";
import OrderService from "../services/order.service";

class Orders extends Component {
    constructor(props) {
        super(props);
        this.state = {
            username: "",
            orders: [],
            currentOrder: null,
            currentIndex: -1
        }

        this.getOrders = this.getOrders.bind(this);
    }

    componentDidMount() {
        AuthService.getInfo().then(
            response => {
                this.setState({
                    username: response.data.username,
                })
            });

        this.getOrders();
    }

    getOrders() {
        OrderService.getAllOrders().then(
            response => {
                this.setState({
                    orders: response.data
                })
            }
        )
    }

    setActiveOrder(order, index) {
        this.setState({
            currentOrder: order,
            currentIndex: index
        });
    }

    render() {
        const {orders, currentIndex} = this.state;
        return (
            <div className="list-group">
                {orders &&
                    orders.map((order, index) => (
                        <div
                            className={
                                "list-group-item d-flex justify-content-between align-items-center " +
                                (index === currentIndex ? "active" : "")
                            }
                            key={index}
                        >
                            <div className="d-flex flex-wrap">
                                <span className="me-3">ID: {order.orderId}</span>
                                <span className="me-3"> Product: {order.product.name}</span>
                                <span className="me-3"> Quantity: {order.quantity}</span>
                                <span className="me-3"> Amount: {order.amount}</span>
                                <span className="me-3"> Status: {order.status !== "FAILED" ? order.status : "CANCELLED"}</span>
                            </div>
                            <button
                                className="btn btn-outline-secondary"
                                onClick={() => this.props.router.navigate(`/order/${order.orderId}`)}
                            >
                                View Detail
                            </button>
                        </div>
                    ))}
            </div>
        )
    }
}

export default withRouter(Orders);