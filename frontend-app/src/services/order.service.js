import http from "../http-common";

class OrderService {
  getAllOrders() {
    return http
      .get("/order")
      .then((response) => {
        return response;
      })
      .catch((error) => {
        console.error("Error during getting all orders:", error);
        throw error;
      });
  }

  newOrder(productId, quantity) {
    return http
      .post("/order", { productId, quantity })
      .then((response) => {
        return response;
      })
      .catch((error) => {
        console.error("Error during making order:", error);
        throw error;
      });
  }

  getOrder(id) {
    return http
      .get(`/order/${id}`)
      .then((response) => {
        return response.data;
      })
      .catch((error) => {
        console.error(`Error during getting order ${id}:`, error);
      });
  }

  cancelOrder(id) {
    return http
      .put(`http://localhost:8080/order/${id}`)
      .then((response) => {
        return response.data;
      })
      .catch((error) => {
        console.error(`Error during getting order ${id}:`, error);
      });
  }
}

// eslint-disable-next-line import/no-anonymous-default-export
export default new OrderService();
