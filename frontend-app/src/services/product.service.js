import http from "../http-common";

class ProductService {
    getAllProducts() {
        return http.get("/product")
            .then((response) => {
                return response;
            })
            .catch(error => {
                console.error("Error during getting all products:", error);
                throw error;
            });
    }
}

// eslint-disable-next-line import/no-anonymous-default-export
export default new ProductService();