package com.practice09group04.backend.bank.controller;

import com.practice09group04.backend.bank.dto.InvoiceDto;
import com.practice09group04.backend.bank.dto.PaymentDto;
import com.practice09group04.backend.bank.dto.PaymentResultDto;
import com.practice09group04.backend.bank.entity.Invoice;
import com.practice09group04.backend.bank.errors.InsufficientBalanceException;
import com.practice09group04.backend.shared.model.INVOICE_STATUS;
import com.practice09group04.backend.bank.service.InvoiceService;
import com.practice09group04.backend.bank.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Optional;

@Controller
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;
    InvoiceService invoiceService;

    public PaymentController(InvoiceService invoiceService, PaymentService paymentService) {
        this.invoiceService = invoiceService;
        this.paymentService = paymentService;
    }

    @GetMapping("/pay/{invoiceId}")
    public String viewPayment(@RequestParam String redirect,@PathVariable Long invoiceId, Model model) {

        InvoiceDto invoice = invoiceService.getInvoice(invoiceId);


        model.addAttribute("invoice", invoice);


        if (invoice.getStatus() != INVOICE_STATUS.AWAITING_PAYMENT) {

            model.addAttribute("redirectUrl", redirect);

            PaymentResultDto paymentResultDto = new PaymentResultDto(invoice.getStatus());

            model.addAttribute("paymentResultDto", paymentResultDto);

            return "result";
        }

        model.addAttribute("errorMsg","");

        model.addAttribute("paymentRequest",new PaymentDto(invoiceId,redirect));

        //model.addAttribute("paymentDto", new Invoice(invoiceId));
        return "pay";
    }

    @PostMapping("/pay/{invoiceId}")
    public String pay(@ModelAttribute PaymentDto paymentDto, Model model) {

        PaymentResultDto paymentResultDto = paymentService.authorizePaymentForInvoice(
                paymentDto
        );

        model.addAttribute("redirectUrl", paymentDto.getRedirect_url());
        model.addAttribute("paymentResultDto",paymentResultDto);
        model.addAttribute("invoice", invoiceService.getInvoice(paymentDto.getInvoiceId()));

        return "result";

    }
}
