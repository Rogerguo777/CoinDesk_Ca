package com.cathay.coindesk.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cathay.coindesk.dto.TransformedApiResponse;
import com.cathay.coindesk.model.Currency;
import com.cathay.coindesk.repository.CurrencyRepository;
import com.cathay.coindesk.service.CoindeskService;

@RestController
@RequestMapping("/api")
public class CurrencyController {
	@Autowired
	private CurrencyRepository currencyRepository;

	@Autowired
	private CoindeskService coindeskService;

	@GetMapping("/currency")
	public List<Currency> getAllCurrencies() {
		return currencyRepository.findAll();
	}

	@GetMapping("/currency/{code}")
	public ResponseEntity<Currency> getCurrencyByCode(@PathVariable String code) {
		return currencyRepository.findById(code).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	@PostMapping("/currency")
	public ResponseEntity<Currency> createCurrency(@RequestBody Currency currency) {
		if (currencyRepository.existsById(currency.getCode())) {
			return ResponseEntity.badRequest().build();
		}
		Currency saved = currencyRepository.save(currency);
		return ResponseEntity.ok(saved);
	}

	@PutMapping("/currency/{code}")
	public ResponseEntity<Currency> updateCurrency(@PathVariable String code, @RequestBody Currency details) {
		return currencyRepository.findById(code).map(currency -> {
			currency.setChineseName(details.getChineseName());
			Currency updated = currencyRepository.save(currency);
			return ResponseEntity.ok(updated);
		}).orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/currency/{code}")
	public ResponseEntity<Void> deleteCurrency(@PathVariable String code) {
		if (!currencyRepository.existsById(code)) {
			return ResponseEntity.notFound().build();
		}
		currencyRepository.deleteById(code);
		return ResponseEntity.ok().build();
	}

	@GetMapping("/coindesk/transformed")
	public ResponseEntity<TransformedApiResponse> getTransformedCoindeskData() {
		return ResponseEntity.ok(coindeskService.getTransformedData());
	}
}
