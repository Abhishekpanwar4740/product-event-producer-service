package com.appsdeveloperblog.ws.products.service;

import com.appsdeveloperblog.ws.products.dto.CreateProductRestModel;

import java.util.concurrent.ExecutionException;


public interface ProductService {
    String createProduct(CreateProductRestModel product);
    String createProductSync(CreateProductRestModel product) throws ExecutionException, InterruptedException;
}
