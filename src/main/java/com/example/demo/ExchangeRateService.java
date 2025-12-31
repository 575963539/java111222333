package com.example.demo;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Service
public class ExchangeRateService {

    // 模拟汇率数据，实际项目中应从数据库或外部API获取
    private final Map<String, BigDecimal> exchangeRates = new HashMap<>();

    public ExchangeRateService() {
        // 初始化一些常用汇率（以USD为基准）
        exchangeRates.put("USD_CNY", new BigDecimal("7.2"));
        exchangeRates.put("USD_EUR", new BigDecimal("0.85"));
        exchangeRates.put("CNY_USD", new BigDecimal("0.139"));
        exchangeRates.put("EUR_USD", new BigDecimal("1.18"));
    }

    /**
     * 转换货币
     * @param amount 原始金额
     * @param fromCurrency 源货币代码
     * @param toCurrency 目标货币代码
     * @return 转换后的金额
     */
    public BigDecimal convertCurrency(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return amount;
        }

        // 获取汇率
        String rateKey = fromCurrency + "_" + toCurrency;
        BigDecimal exchangeRate = exchangeRates.get(rateKey);

        if (exchangeRate == null) {
            // 尝试通过USD作为中介进行转换
            BigDecimal fromToUSD = exchangeRates.get(fromCurrency + "_USD");
            BigDecimal usdToTo = exchangeRates.get("USD_" + toCurrency);

            if (fromToUSD != null && usdToTo != null) {
                exchangeRate = fromToUSD.multiply(usdToTo);
            } else {
                throw new IllegalArgumentException("不支持的货币转换: " + fromCurrency + " -> " + toCurrency);
            }
        }

        return amount.multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 获取指定货币对的汇率
     * @param fromCurrency 源货币代码
     * @param toCurrency 目标货币代码
     * @return 汇率值
     */
    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return BigDecimal.ONE;
        }

        String rateKey = fromCurrency + "_" + toCurrency;
        BigDecimal rate = exchangeRates.get(rateKey);

        if (rate == null) {
            BigDecimal fromToUSD = exchangeRates.get(fromCurrency + "_USD");
            BigDecimal usdToTo = exchangeRates.get("USD_" + toCurrency);

            if (fromToUSD != null && usdToTo != null) {
                rate = fromToUSD.multiply(usdToTo);
            } else {
                throw new IllegalArgumentException("不支持的货币对: " + fromCurrency + " -> " + toCurrency);
            }
        }

        return rate;
    }
}
