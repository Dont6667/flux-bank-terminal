package com.banking.cardservice.controller;

import com.banking.cardservice.dto.CardAuthRequest;
import com.banking.cardservice.dto.CardAuthResponse;
import com.banking.cardservice.dto.CardResponse;
import com.banking.cardservice.dto.CreateCardRequest;
import com.banking.cardservice.service.CardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/cards")
@CrossOrigin(origins = "*")
public class CardController {
    
    @Autowired
    private CardService cardService;
    
    @PostMapping
    public ResponseEntity<CardResponse> createCard(@RequestBody CreateCardRequest request) {
        try {
            CardResponse card = cardService.createCard(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(card);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CardResponse> getCardById(@PathVariable Long id) {
        Optional<CardResponse> card = cardService.getCardById(id);
        return card.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/number/{cardNumber}")
    public ResponseEntity<CardResponse> getCardByNumber(@PathVariable String cardNumber) {
        Optional<CardResponse> card = cardService.getCardByNumber(cardNumber);
        return card.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<CardResponse>> getCardsByAccountId(@PathVariable Long accountId) {
        List<CardResponse> cards = cardService.getCardsByAccountId(accountId);
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping
    public ResponseEntity<List<CardResponse>> getAllCards() {
        List<CardResponse> cards = cardService.getAllCards();
        return ResponseEntity.ok(cards);
    }
    
    @PostMapping("/authenticate")
    public ResponseEntity<CardAuthResponse> authenticateCard(@RequestBody CardAuthRequest request) {
        CardAuthResponse response = cardService.authenticateCard(request);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/block")
    public ResponseEntity<CardResponse> blockCard(@PathVariable Long id) {
        try {
            CardResponse card = cardService.blockCard(id);
            return ResponseEntity.ok(card);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/unblock")
    public ResponseEntity<CardResponse> unblockCard(@PathVariable Long id) {
        try {
            CardResponse card = cardService.unblockCard(id);
            return ResponseEntity.ok(card);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/change-pin")
    public ResponseEntity<CardResponse> changePin(@PathVariable Long id, 
                                                  @RequestParam String oldPin, 
                                                  @RequestParam String newPin) {
        try {
            CardResponse card = cardService.changePin(id, oldPin, newPin);
            return ResponseEntity.ok(card);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
