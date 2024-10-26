import React, { Component } from "react";
import AuthService from "../services/auth.service";
import { withRouter } from "../common/with-router";
import { Box, Heading, HStack, Stack } from "@chakra-ui/react";

class Register extends Component {
  constructor(props) {
    super(props);
    this.state = {
      username: "",
      password: "",
      email: "",
      message: "",
      success: false,
    };

    this.onChangeUsername = this.onChangeUsername.bind(this);
    this.onChangePassword = this.onChangePassword.bind(this);
    this.onChangeEmail = this.onChangeEmail.bind(this);
    this.register = this.register.bind(this);
    this.login = this.login.bind(this);
  }

  onChangeUsername(e) {
    this.setState({
      username: e.target.value,
    });
  }

  onChangePassword(e) {
    this.setState({
      password: e.target.value,
    });
  }

  onChangeEmail(e) {
    this.setState({
      email: e.target.value,
    });
  }

  register(e) {
    e.preventDefault();

    AuthService.register(this.state.username, this.state.password, this.state.email).then(
      (response) => {
        this.setState({
          message: "Registered successfully.",
          success: true,
        });
        //this.props.onRegisterSuccess();
        this.props.router.navigate("/store");
      },
      (error) => {
        this.setState({
          success: false,
          message: "Either username or password is illegal.",
        });
      }
    );
  }

  login(e) {
    e.preventDefault();

    AuthService.login(this.state.username, this.state.password).then(
      (response) => {
        this.setState({
          message: "Login successfully.",
          success: true,
        });
        //this.props.onRegisterSuccess();
        this.props.router.navigate("/store");
      },
      (error) => {
        this.setState({
          success: false,
          message: "Either username or password is incorrect.",
        });
      }
    );
  }

  render() {
    const { username, password, email, message } = this.state;

    return (
      <div className="submit-form">
        <Heading>Welcome to Store App</Heading>

        <div>
          <div className="form-group">
            <label htmlFor="username">Username</label>
            <input
                type="text"
                className="form-control"
                id="username"
                required
                value={username}
                onChange={this.onChangeUsername}
                name="username"
            />
          </div>

          <div className="form-group">
            <label htmlFor="password">Password</label>
            <input
                type="text"
                className="form-control"
                id="password"
                required
                value={password}
                onChange={this.onChangePassword}
                name="password"
            />
          </div>

          <div className="form-group">
            <label htmlFor="email">Email</label>
            <input
                type="text"
                className="form-control"
                id="email"
                required
                value={email}
                onChange={this.onChangeEmail}
                name="email"
            />
          </div>

          <HStack mt={4} spacing={2}>
            <button onClick={this.register} className="btn btn-success">
              Sign Up
            </button>
            <button onClick={this.login} className="btn btn-success">
              Login
            </button>
          </HStack>
        </div>

        {message && <div className="alert alert-danger">{message}</div>}
      </div>
    );
  }
}

export default withRouter(Register);
