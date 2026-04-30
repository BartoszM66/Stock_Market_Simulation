package org.bartoszm.stockmarket.dto;

import java.util.List;

public record BankSetRequestDto(List<StockDto> stocks) {}