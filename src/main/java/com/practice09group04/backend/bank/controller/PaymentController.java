package com.practice09group04.backend.bank.controller;

import com.practice09group04.backend.bank.dto.InvoiceDto;
import com.practice09group04.backend.bank.dto.PaymentDto;
import com.practice09group04.backend.bank.entity.Invoice;
import com.practice09group04.backend.bank.service.InvoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Optional;

@Controller
@RequestMapping("/payment")
public class PaymentController {

    InvoiceService invoiceService;

    public PaymentController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping("/pay/{invoiceId}")
    public String viewPayment(@RequestParam String redirect,@PathVariable Long invoiceId, Model model) {

        InvoiceDto invoice = invoiceService.getInvoice(invoiceId);

        model.addAttribute("invoice", invoice);
        model.addAttribute("paymentRequest",new PaymentDto(invoiceId,redirect));

        //model.addAttribute("paymentDto", new Invoice(invoiceId));
        return "pay";
    }

    @PostMapping("/pay/{invoiceId}")
    public RedirectView pay(@ModelAttribute PaymentDto paymentDto) {


        return new RedirectView(paymentDto.getRedirect_url());
    }
}
