
package com.stocktrading.stockprice;

import com.stocktrading.models.Stock;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class FileStockPriceRepository implements StockPriceRepository {

    private final Path directory;

    private final ConcurrentHashMap<String, Object> fileLocks = new ConcurrentHashMap<>();

    public FileStockPriceRepository(Path directory) throws IOException {
        this.directory = directory;
        Files.createDirectories(directory);
    }

    private Path getFilePath(Stock stock) {

        String symbol = stock.getStockSymbol();

        if (!symbol.matches("[A-Z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid stock symbol");
        }

        return directory.resolve(symbol.toLowerCase() + "_stock.txt");
    }

    private Object getLock(Stock stock) {
        return fileLocks.computeIfAbsent(
                stock.getStockSymbol(),
                key -> new Object()
        );
    }

    @Override
    public void savePrice(
            Stock stock,
            Instant timestamp,
            BigDecimal price
    ) throws IOException {

        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Invalid stock price");
        }

        synchronized (getLock(stock)) {

            Path file = getFilePath(stock);

            if (Files.notExists(file) || Files.size(file) == 0) {
                Files.writeString(
                        file,
                        "timestamp,price" + System.lineSeparator(),
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND
                );
            }

            String record =
                    timestamp + "," + price.toPlainString()
                            + System.lineSeparator();

            Files.writeString(
                    file,
                    record,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        }
    }

    @Override
    public Optional<BigDecimal> getLatestPrice(Stock stock) throws IOException {

        synchronized (getLock(stock)) {

            Path file = getFilePath(stock);

            if (Files.notExists(file) || Files.size(file) == 0) {
                return Optional.empty();
            }

            try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "r")) {
                long pointer = raf.length() - 1;
                ByteArrayOutputStream lineBytes = new ByteArrayOutputStream();

                while (pointer >= 0) {
                    raf.seek(pointer);
                    int b = raf.read();

                    if (b == '\n' || b == '\r') {
                        Optional<BigDecimal> price = parsePriceLine(lineBytes);
                        if (price.isPresent()) {
                            return price;
                        }
                        lineBytes.reset();
                    } else {
                        lineBytes.write(b);
                    }

                    pointer--;
                }

                // Handle the first line if there is no preceding newline
                return parsePriceLine(lineBytes);
            }
        }
    }

    private Optional<BigDecimal> parsePriceLine(ByteArrayOutputStream reversedBytes) {
        if (reversedBytes.size() == 0) {
            return Optional.empty();
        }

        byte[] raw = reversedBytes.toByteArray();
        for (int left = 0, right = raw.length - 1; left < right; left++, right--) {
            byte tmp = raw[left];
            raw[left] = raw[right];
            raw[right] = tmp;
        }

        String line = new String(raw, StandardCharsets.UTF_8).trim();
        if (line.isEmpty() || line.equals("timestamp,price")) {
            return Optional.empty();
        }

        String[] parts = line.split(",");
        if (parts.length != 2) {
            return Optional.empty();
        }

        try {
            BigDecimal price = new BigDecimal(parts[1].trim());
            if (price.signum() > 0) {
                return Optional.of(price);
            }
        } catch (NumberFormatException ignored) {
            // Skip malformed records.
        }

        return Optional.empty();
    }
}
