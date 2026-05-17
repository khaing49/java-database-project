package com.project.code.Controller;
import com.project.code.Repo.ProductRepository;
import com.project.code.Repo.InventoryRepository;

import com.project.code.Model.Product;

import com.project.code.Service.ServiceClass;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.dao.DataIntegrityViolationException;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;



@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ServiceClass serviceClass;

    @PostMapping("/add")
    public String addProduct(@RequestBody Product product) {
        try {

            boolean valid =
                    serviceClass.validateProduct(product);

            if (!valid) {
                return "Product Already Exists";
            }

            productRepository.save(product);

            return "Product Saved Successfully";

        } catch (DataIntegrityViolationException e) {

            return "Database Error";
        }
    }

    @GetMapping("/product/{id}")
    public Map<String, Object> getProductbyId(@PathVariable long id) {

        // Find product by ID
        Product product = productRepository
                .findById(id)
                .orElse(null);

        // Create response map
        Map<String, Object> response = new HashMap<>();

        // Add product to response
        response.put("products", product);

        return response;
    }

    @PutMapping("/update")
    public Map<String, String> updateProduct(
            @RequestBody Product product) {

        // Update product
        productRepository.save(product);

        // Create response map
        Map<String, String> response = new HashMap<>();

        // Success message
        response.put("message", "Product Updated Successfully");

        return response;
    }

    @GetMapping("/category/{name}/{category}")
    public Map<String, Object> filterbyCategoryProduct(
            @PathVariable String name,
            @PathVariable String category) {

        List<Product> products;

        // If both name and category are null
        if (name.equals("null") && category.equals("null")) {

            products = productRepository.findAll();

        }
        // If name is null
        else if (name.equals("null")) {

            products = productRepository.findByCategory(category);

        }
        // If category is null
        else if (category.equals("null")) {

            products = productRepository.findByNameContaining(name);

        }
        // Filter by both name and category
        else {

            products = productRepository
                    .findByNameContainingAndCategory(name, category);
        }

        // Create response map
        Map<String, Object> response = new HashMap<>();

        // Add products to response
        response.put("products", products);

        return response;
    }

    // 7. List All Products
    @GetMapping
    public Map<String, Object> listProduct() {

        // Fetch all products
        List<Product> products = productRepository.findAll();

        // Create response map
        Map<String, Object> response = new HashMap<>();

        // Add products to response
        response.put("products", products);

        return response;
    }


    // 8. Get Products by Category and Store ID
    @GetMapping("/filter/{category}/{storeid}")
    public Map<String, Object> getProductbyCategoryAndStoreId(
            @PathVariable String category,
            @PathVariable long storeid) {

        // Fetch filtered products
        List<Product> products =
                productRepository.findByCategory(
                        category);

        // Create response map
        Map<String, Object> response = new HashMap<>();

        // Add products to response
        response.put("product", products);

        return response;
    }


    // 9. Delete Product
    @DeleteMapping("/{id}")
    public Map<String, String> deleteProduct(
            @PathVariable long id) {

        Map<String, String> response = new HashMap<>();

        // Validate product ID
        boolean valid =
                serviceClass.ValidateProductId(id);

        if (!valid) {

            response.put("message", "Product Not Found");
            return response;
        }

        // Delete inventory related to product
        inventoryRepository.deleteByProductId(id);

        // Delete product
        productRepository.deleteById(id);

        // Success message
        response.put("message", "Product Deleted Successfully");

        return response;
    }


    // 10. Search Product by Name
    @GetMapping("/searchProduct/{name}")
    public Map<String, Object> searchProduct(
            @PathVariable String name) {

        // Search products by name
        List<Product> products =
                productRepository.findByNameContaining(name);

        // Create response map
        Map<String, Object> response = new HashMap<>();

        // Add products to response
        response.put("products", products);

        return response;
    }



// 1. Set Up the Controller Class:
//    - Annotate the class with `@RestController` to designate it as a REST controller for handling HTTP requests.
//    - Map the class to the `/product` URL using `@RequestMapping("/product")`.


// 2. Autowired Dependencies:
//    - Inject the following dependencies via `@Autowired`:
//        - `ProductRepository` for CRUD operations on products.
//        - `ServiceClass` for product validation and business logic.
//        - `InventoryRepository` for managing the inventory linked to products.


// 3. Define the `addProduct` Method:
//    - Annotate with `@PostMapping` to handle POST requests for adding a new product.
//    - Accept `Product` object in the request body.
//    - Validate product existence using `validateProduct()` in `ServiceClass`.
//    - Save the valid product using `save()` method of `ProductRepository`.
//    - Catch exceptions (e.g., `DataIntegrityViolationException`) and return appropriate error message.


// 4. Define the `getProductbyId` Method:
//    - Annotate with `@GetMapping("/product/{id}")` to handle GET requests for retrieving a product by ID.
//    - Accept product ID via `@PathVariable`.
//    - Use `findById(id)` method from `ProductRepository` to fetch the product.
//    - Return the product in a `Map<String, Object>` with key `products`.


 // 5. Define the `updateProduct` Method:
//    - Annotate with `@PutMapping` to handle PUT requests for updating an existing product.
//    - Accept updated `Product` object in the request body.
//    - Use `save()` method from `ProductRepository` to update the product.
//    - Return a success message with key `message` after updating the product.


// 6. Define the `filterbyCategoryProduct` Method:
//    - Annotate with `@GetMapping("/category/{name}/{category}")` to handle GET requests for filtering products by `name` and `category`.
//    - Use conditional filtering logic if `name` or `category` is `"null"`.
//    - Fetch products based on category using methods like `findByCategory()` or `findProductBySubNameAndCategory()`.
//    - Return filtered products in a `Map<String, Object>` with key `products`.


 // 7. Define the `listProduct` Method:
//    - Annotate with `@GetMapping` to handle GET requests to fetch all products.
//    - Fetch all products using `findAll()` method from `ProductRepository`.
//    - Return all products in a `Map<String, Object>` with key `products`.


// 8. Define the `getProductbyCategoryAndStoreId` Method:
//    - Annotate with `@GetMapping("filter/{category}/{storeid}")` to filter products by `category` and `storeId`.
//    - Use `findProductByCategory()` method from `ProductRepository` to retrieve products.
//    - Return filtered products in a `Map<String, Object>` with key `product`.


// 9. Define the `deleteProduct` Method:
//    - Annotate with `@DeleteMapping("/{id}")` to handle DELETE requests for removing a product by its ID.
//    - Validate product existence using `ValidateProductId()` in `ServiceClass`.
//    - Remove product from `Inventory` first using `deleteByProductId(id)` in `InventoryRepository`.
//    - Remove product from `Product` using `deleteById(id)` in `ProductRepository`.
//    - Return a success message with key `message` indicating product deletion.


 // 10. Define the `searchProduct` Method:
//    - Annotate with `@GetMapping("/searchProduct/{name}")` to search for products by `name`.
//    - Use `findProductBySubName()` method from `ProductRepository` to search products by name.
//    - Return search results in a `Map<String, Object>` with key `products`.


  
    
}
