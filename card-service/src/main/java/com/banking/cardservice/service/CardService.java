package com.banking.cardservice.service;

import com.banking.cardservice.dto.CardAuthRequest;
import com.banking.cardservice.dto.CardAuthResponse;
import com.banking.cardservice.dto.CardResponse;
import com.banking.cardservice.dto.CreateCardRequest;
import com.banking.cardservice.entity.Card;
import com.banking.cardservice.entity.CardStatus;
import com.banking.cardservice.repository.CardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CardService {
    
    @Autowired
    private CardRepository cardRepository;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    public CardResponse createCard(CreateCardRequest request) {
        // Проверяем, что карта с таким номером не существует
        if (cardRepository.existsByCardNumber(request.getCardNumber())) {
            throw new RuntimeException("Карта с номером " + request.getCardNumber() + " уже существует");
        }
        
        // Проверяем, что дата истечения в будущем
        if (request.getExpiryDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Дата истечения карты не может быть в прошлом");
        }
        
        Card card = new Card();
        card.setCardNumber(request.getCardNumber());
        card.setAccountId(request.getAccountId());
        card.setCardHolderName(request.getCardHolderName());
        card.setPinHash(passwordEncoder.encode(request.getPin()));
        card.setExpiryDate(request.getExpiryDate());
        card.setStatus(request.getStatus());
        card.setIsBlocked(false);
        
        Card savedCard = cardRepository.save(card);
        return convertToResponse(savedCard);
    }
    
    public Optional<CardResponse> getCardById(Long id) {
        return cardRepository.findById(id)
                .map(this::convertToResponse);
    }
    
    public Optional<CardResponse> getCardByNumber(String cardNumber) {
        return cardRepository.findByCardNumber(cardNumber)
                .map(this::convertToResponse);
    }
    
    public List<CardResponse> getCardsByAccountId(Long accountId) {
        return cardRepository.findByAccountId(accountId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CardResponse> getAllCards() {
        return cardRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public CardAuthResponse authenticateCard(CardAuthRequest request) {
        Optional<Card> cardOpt = cardRepository.findActiveCardByNumber(request.getCardNumber());
        
        if (cardOpt.isEmpty()) {
            return new CardAuthResponse(false, "Карта не найдена или заблокирована");
        }
        
        Card card = cardOpt.get();
        
        // Проверяем дату истечения
        if (card.getExpiryDate().isBefore(LocalDate.now())) {
            return new CardAuthResponse(false, "Карта истекла");
        }
        
        // Проверяем PIN
        if (!passwordEncoder.matches(request.getPin(), card.getPinHash())) {
            return new CardAuthResponse(false, "Неверный PIN код");
        }
        
        // Генерируем JWT токен (упрощенная версия)
        String token = generateToken(card);
        
        return new CardAuthResponse(true, "Аутентификация успешна", token, 
                                   card.getAccountId(), card.getCardNumber());
    }
    
    public CardResponse blockCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));
        
        card.setStatus(CardStatus.BLOCKED);
        card.setIsBlocked(true);
        Card updatedCard = cardRepository.save(card);
        return convertToResponse(updatedCard);
    }
    
    public CardResponse unblockCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));
        
        card.setStatus(CardStatus.ACTIVE);
        card.setIsBlocked(false);
        Card updatedCard = cardRepository.save(card);
        return convertToResponse(updatedCard);
    }
    
    public CardResponse changePin(Long cardId, String oldPin, String newPin) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Карта не найдена"));
        
        // Проверяем старый PIN
        if (!passwordEncoder.matches(oldPin, card.getPinHash())) {
            throw new RuntimeException("Неверный старый PIN код");
        }
        
        // Устанавливаем новый PIN
        card.setPinHash(passwordEncoder.encode(newPin));
        Card updatedCard = cardRepository.save(card);
        return convertToResponse(updatedCard);
    }
    
    private String generateToken(Card card) {
        // Упрощенная генерация токена (в реальной системе используйте JWT)
        return "TOKEN_" + card.getId() + "_" + System.currentTimeMillis();
    }
    
    private CardResponse convertToResponse(Card card) {
        CardResponse response = new CardResponse();
        response.setId(card.getId());
        response.setCardNumber(card.getCardNumber());
        response.setAccountId(card.getAccountId());
        response.setCardHolderName(card.getCardHolderName());
        response.setExpiryDate(card.getExpiryDate());
        response.setStatus(card.getStatus());
        response.setIsBlocked(card.getIsBlocked());
        response.setCreatedAt(card.getCreatedAt());
        response.setUpdatedAt(card.getUpdatedAt());
        return response;
    }
}
