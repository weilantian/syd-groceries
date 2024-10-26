import React, { Component } from "react";
import { Link, Route, Routes, Navigate } from "react-router-dom";
import "bootstrap/dist/css/bootstrap.min.css";
import "./App.css";

import { ChakraProvider } from "@chakra-ui/react";
import Register from "./components/register.component";
import Store from "./components/store.component";
import Order from "./components/order.component";
import Orders from "./components/orders.component";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import AuthService from "./services/auth.service";

const queryClient = new QueryClient();

class App extends Component {
  constructor(props) {
    super(props);
    this.state = {
      loginSuccess: true
    };
  }

  render() {
    const { loginSuccess } = this.state;

    return (
      <QueryClientProvider client={queryClient}>
        <ChakraProvider>
          <div>
            <div>
              {loginSuccess ? (
                <nav className="navbar navbar-expand navbar-dark bg-dark">
                  <Link to="/store" className="navbar-brand">
                    Store
                  </Link>
                  <div className="navbar-nav mr-auto">
                    <li className="nav-item">
                      <Link to={"/order"} className="nav-link">
                        orders
                      </Link>
                    </li>
                  </div>
                </nav>
              ) : (
                <Navigate to="/register" />
              )}

              <div className="container mt-3">
                <Routes>
                  <Route path="/" element={<Store />} />
                  <Route path="/store" element={<Store />} />
                  <Route path="/order" element={<Orders />} />
                  <Route path="/order/:id" element={<Order />} />
                  <Route path="/register" element={<Register />} />
                </Routes>
              </div>
            </div>
          </div>
        </ChakraProvider>
      </QueryClientProvider>
    );
  }
}

export default App;
