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
        if (error.status == 412) {
          alert(
            "Create new order failed as there is insufficient stock available for this product"
          );
        }
        throw error;
      });
  }

  async getOrder(id) {
    const result = await http.get(`/order/${id}`);
    if (!result.status == 200) {
      if (result.status == 404) {
        throw new Error("The order can not be found");
      }
      throw new Error("An unknown error is encountered");
    }
    return result.data;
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
