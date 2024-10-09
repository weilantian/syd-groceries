package com.practice09group04.backend.bank.controller;

import com.practice09group04.backend.bank.dto.InvoiceDto;
import com.practice09group04.backend.bank.dto.PaymentDto;
import com.practice09group04.backend.bank.entity.Invoice;
import com.practice09group04.backend.bank.service.InvoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/payment")
public class PaymentController {

    InvoiceService invoiceService;

    public PaymentController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping("/pay/{invoiceId}")
    public String viewPayment(@PathVariable Long invoiceId,Model model) {

        InvoiceDto invoice = invoiceService.getInvoice(invoiceId);

        model.addAttribute("invoice",invoice);

        //model.addAttribute("paymentDto", new Invoice(invoiceId));
        return "pay";
    }

    @PostMapping("/pay")
    public String pay(@ModelAttribute PaymentDto paymentDto , Model model) {
        return "result";
    }
}
