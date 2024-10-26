import http from "../http-common";

class AuthService {
  getUser() {
    return JSON.parse(localStorage.getItem("user"));
  }

  getInfo() {
    return http
      .get("/auth/info")
      .then((response) => {
        if (response.data.username) {
          return response;
        }
      })
      .catch((error) => {
        console.error("Error during Info:", error);
        throw error;
      });
  }

  login(username, password, email) {
    return http
      .post("/auth/login", { username, password, email })
      .then((response) => {
        if (response.data.access_token) {
          localStorage.setItem("user", JSON.stringify(response.data));
        }
        return response;
      })
      .catch((error) => {
        console.error("Error during login:", error);
        throw error;
      });
  }

  logout() {
    localStorage.removeItem("user");
  }

  register(username, password, email) {
    return http
      .post("/auth/signup", { username, password, email })
      .then((response) => {
        if (response.data.access_token) {
          localStorage.setItem("user", JSON.stringify(response.data));
        }
        return response;
      })
      .catch((error) => {
        console.error("Error during registering:", error);
        throw error;
      });
  }
}

// eslint-disable-next-line import/no-anonymous-default-export
export default new AuthService();
