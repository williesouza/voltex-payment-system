package com.voltex.saga.controller;

import com.voltex.saga.domain.PaymentSagaState;
import com.voltex.saga.domain.SuspensionSagaState;
import com.voltex.saga.repository.PaymentSagaRepository;
import com.voltex.saga.repository.SuspensionSagaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sagas")
@RequiredArgsConstructor
public class SagaQueryController {

    private final PaymentSagaRepository paymentSagaRepository;
    private final SuspensionSagaRepository suspensionSagaRepository;

    @GetMapping("/payment/{sagaId}")
    public ResponseEntity<PaymentSagaState> getPaymentSaga(@PathVariable String sagaId) {
        return paymentSagaRepository.findById(sagaId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/suspension/{sagaId}")
    public ResponseEntity<SuspensionSagaState> getSuspensionSaga(@PathVariable String sagaId) {
        return suspensionSagaRepository.findById(sagaId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
