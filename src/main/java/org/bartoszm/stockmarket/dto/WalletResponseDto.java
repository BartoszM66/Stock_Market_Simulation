package org.bartoszm.stockmarket.dto;

import java.util.List;

public record WalletResponseDto(String id, List<StockDto> stocks) {}