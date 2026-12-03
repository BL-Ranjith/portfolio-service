package com.portfolio.config;

import com.portfolio.entity.Stock;
import com.portfolio.repository.StockRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StockDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(StockDataInitializer.class);

    private final StockRepository stockRepository;

    public StockDataInitializer(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    public void run(String... args) {
        if (stockRepository.count() > 0) {
            return;
        }
        List<Stock> nse50 = List.of(
                stock("RELIANCE", "Reliance Industries Ltd", "Energy"),
                stock("TCS", "Tata Consultancy Services Ltd", "IT"),
                stock("HDFCBANK", "HDFC Bank Ltd", "Banking"),
                stock("ICICIBANK", "ICICI Bank Ltd", "Banking"),
                stock("INFY", "Infosys Ltd", "IT"),
                stock("HINDUNILVR", "Hindustan Unilever Ltd", "FMCG"),
                stock("ITC", "ITC Ltd", "FMCG"),
                stock("SBIN", "State Bank of India", "Banking"),
                stock("BHARTIARTL", "Bharti Airtel Ltd", "Telecom"),
                stock("KOTAKBANK", "Kotak Mahindra Bank Ltd", "Banking"),
                stock("LT", "Larsen & Toubro Ltd", "Infrastructure"),
                stock("AXISBANK", "Axis Bank Ltd", "Banking"),
                stock("ASIANPAINT", "Asian Paints Ltd", "Consumer Durables"),
                stock("MARUTI", "Maruti Suzuki India Ltd", "Automobile"),
                stock("SUNPHARMA", "Sun Pharmaceutical Industries Ltd", "Pharma"),
                stock("TITAN", "Titan Company Ltd", "Consumer Durables"),
                stock("BAJFINANCE", "Bajaj Finance Ltd", "Financial Services"),
                stock("ULTRACEMCO", "UltraTech Cement Ltd", "Cement"),
                stock("WIPRO", "Wipro Ltd", "IT"),
                stock("NESTLEIND", "Nestle India Ltd", "FMCG"),
                stock("HCLTECH", "HCL Technologies Ltd", "IT"),
                stock("POWERGRID", "Power Grid Corporation of India Ltd", "Power"),
                stock("NTPC", "NTPC Ltd", "Power"),
                stock("ONGC", "Oil and Natural Gas Corporation Ltd", "Energy"),
                stock("TATAMOTORS", "Tata Motors Ltd", "Automobile"),
                stock("TATASTEEL", "Tata Steel Ltd", "Metals"),
                stock("JSWSTEEL", "JSW Steel Ltd", "Metals"),
                stock("M&M", "Mahindra & Mahindra Ltd", "Automobile"),
                stock("ADANIENT", "Adani Enterprises Ltd", "Conglomerate"),
                stock("ADANIPORTS", "Adani Ports and Special Economic Zone Ltd", "Infrastructure"),
                stock("COALINDIA", "Coal India Ltd", "Mining"),
                stock("BAJAJFINSV", "Bajaj Finserv Ltd", "Financial Services"),
                stock("TECHM", "Tech Mahindra Ltd", "IT"),
                stock("GRASIM", "Grasim Industries Ltd", "Cement"),
                stock("HINDALCO", "Hindalco Industries Ltd", "Metals"),
                stock("INDUSINDBK", "IndusInd Bank Ltd", "Banking"),
                stock("DRREDDY", "Dr. Reddy's Laboratories Ltd", "Pharma"),
                stock("CIPLA", "Cipla Ltd", "Pharma"),
                stock("DIVISLAB", "Divi's Laboratories Ltd", "Pharma"),
                stock("EICHERMOT", "Eicher Motors Ltd", "Automobile"),
                stock("HEROMOTOCO", "Hero MotoCorp Ltd", "Automobile"),
                stock("BPCL", "Bharat Petroleum Corporation Ltd", "Energy"),
                stock("BRITANNIA", "Britannia Industries Ltd", "FMCG"),
                stock("TATACONSUM", "Tata Consumer Products Ltd", "FMCG"),
                stock("APOLLOHOSP", "Apollo Hospitals Enterprise Ltd", "Healthcare"),
                stock("SBILIFE", "SBI Life Insurance Company Ltd", "Insurance"),
                stock("HDFCLIFE", "HDFC Life Insurance Company Ltd", "Insurance"),
                stock("BAJAJ-AUTO", "Bajaj Auto Ltd", "Automobile"),
                stock("LTIM", "LTIMindtree Ltd", "IT"),
                stock("SHRIRAMFIN", "Shriram Finance Ltd", "Financial Services")
        );
        stockRepository.saveAll(nse50);
        log.info("Seeded {} NSE Top 50 stocks into database", nse50.size());
    }

    private Stock stock(String ticker, String company, String sector) {
        return Stock.builder()
                .tickerSymbol(ticker)
                .companyName(company)
                .exchange("NSE")
                .sector(sector)
                .build();
    }
}
