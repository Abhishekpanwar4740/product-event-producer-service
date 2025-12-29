package com.appsdeveloperblog.ws.products.service;

import com.appsdeveloperblog.ws.products.dto.CreateProductRestModel;
import com.appsdeveloperblog.ws.products.dto.ProductCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Service
public class ProductServiceImpl implements ProductService {
    @Autowired
    KafkaTemplate<String, ProductCreatedEvent> kafkaTemplate;
    private Logger LOGGER = LoggerFactory.getLogger(this.getClass());

    @Override
    public String createProduct(CreateProductRestModel product) {
        String productId = UUID.randomUUID().toString();
        // persist Product details in the database table before publishing an event
        ProductCreatedEvent productCreatedEvent = new ProductCreatedEvent(productId, product.getName(), product.getPrice(), product.getQuantity());
        CompletableFuture<SendResult<String, ProductCreatedEvent>> future = kafkaTemplate.send("product-created-events-topic", productId, productCreatedEvent);
        future.whenComplete((result, exception) -> {
            if (exception != null) {
                LOGGER.error("******* Failed to send message: " + exception.getMessage());
            } else {
                LOGGER.info("******* Message sent successfully: " + result.getRecordMetadata());
            }
        });
        //wait for response
        //future.join();
        LOGGER.info("******* Returning product id");
        return productId;
    }

    @Override
    public String createProductSync(CreateProductRestModel product) throws ExecutionException, InterruptedException {
        String productId = UUID.randomUUID().toString();
        // persist Product details in the database table before publishing an event
        ProductCreatedEvent productCreatedEvent = new ProductCreatedEvent(productId, product.getName(), product.getPrice(), product.getQuantity());
        LOGGER.info("Before publishing a ProductCreatedEvent");
        SendResult<String, ProductCreatedEvent> future = kafkaTemplate.send("product-created-events-topic", productId, productCreatedEvent).get();
        LOGGER.info("Partition: " + future.getRecordMetadata().partition());
        LOGGER.info("Topic: " + future.getRecordMetadata().topic());
        LOGGER.info("Offset: " +  future.getRecordMetadata().offset());
        LOGGER.info("******* Returning product id");
        return productId;
    }
}
