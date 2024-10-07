package com.practice09group04.backend.bank.controller;

import com.practice09group04.backend.bank.dto.PaymentDto;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/payment")
public class PaymentController {

    @GetMapping("/pay/{transactionId}")
    public String viewPayment(@PathVariable Long transactionId,Model model) {
        model.addAttribute("paymentDto", new PaymentDto(transactionId));
        return "pay";
    }

    @PostMapping("/pay")
    public String pay(@ModelAttribute PaymentDto paymentDto , Model model) {
        return "result";
    }
}
