package com.project.code.Controller;

import com.project.code.Model.Inventory;
import com.project.code.Model.Product;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Model.CombinedRequest;
import com.project.code.Service.ServiceClass;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ServiceClass serviceClass;

    @PutMapping("/update")
    public String updateInventory(@RequestBody CombinedRequest request) {

        Product product = request.getProduct();
        Inventory inventory = request.getInventory();

        // Validate Product ID
        boolean isValidProduct =
                serviceClass.ValidateProductId(product.getId());

        if (!isValidProduct) {
            return "Invalid Product ID";
        }

        // Check existing inventory
        Inventory existingInventory =
                serviceClass.getInventoryId(inventory);

        if (existingInventory != null) {

            // Update inventory quantity
            existingInventory.setStockLevel(inventory.getStockLevel());

            // Save updated inventory
            inventoryRepository.save(existingInventory);

            return "Inventory Updated Successfully";
        }

        return "No Inventory Data Available";
    }

    @PostMapping("/save")
    public String saveInventory(@RequestBody Inventory inventory) {

        // Validate inventory
        boolean isValidInventory =
                serviceClass.validateInventory(inventory);

        // If inventory already exists
        if (!isValidInventory) {
            return "Inventory Already Exists";
        }

        // Save inventory
        inventoryRepository.save(inventory);

        return "Inventory Saved Successfully";
    }

    @GetMapping("/products/{storeId}")
    public Map<String, List<Product>> getAllProducts(
            @PathVariable long storeId) {

        // Get products by store ID
        List<Product> products =
                productRepository.findProductsByStoreId(storeId);

        // Create response map
        Map<String, List<Product>> response = new HashMap<>();

        // Add products to map
        response.put("products", products);

        return response;
    }

    @GetMapping("/filter/{category}/{name}")
    public Map<String, List<Product>> getProductName(
            @PathVariable String category,
            @PathVariable String name) {

        List<Product> products;

        // If both are null
        if (category.equals("null") && name.equals("null")) {

            products = productRepository.findAll();

        }
        // If category is null
        else if (category.equals("null")) {

            products = productRepository.findByNameContaining(name);

        }
        // If name is null
        else if (name.equals("null")) {

            products = productRepository.findByCategory(category);

        }
        // Filter by both category and name
        else {

            products = productRepository
                    .findByCategoryAndNameContaining(name,category);
        }

        // Create response map
        Map<String, List<Product>> response = new HashMap<>();

        // Add products to map
        response.put("product", products);

        return response;
    }

    @GetMapping("/search/{storeId}/{name}")
    public Map<String, List<Product>> searchProduct(
            @PathVariable long storeId,
            @PathVariable String name) {

        // Search products by name and store ID
        List<Product> products =
                productRepository.findByNameContainingAndStoreId(
                        name,
                        storeId
                );

        // Create response map
        Map<String, List<Product>> response = new HashMap<>();

        // Add search result to map
        response.put("product", products);

        return response;
    }

    @DeleteMapping("/delete/{id}")
    public Map<String, String> removeProduct(@PathVariable long id) {

        Map<String, String> response = new HashMap<>();

        // Validate product ID
        boolean isValidProduct =
                serviceClass.ValidateProductId(id);

        if (!isValidProduct) {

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

    @GetMapping("/validate/{storeId}/{productId}/{quantity}")
    public boolean validateQuantity(
            @PathVariable long storeId,
            @PathVariable long productId,
            @PathVariable int quantity) {

        // Find inventory by product ID and store ID
        Inventory inventory =
                inventoryRepository.findByProductIdandStoreId(
                        productId,
                        storeId
                );

        // Check if inventory exists
        if (inventory == null) {
            return false;
        }

        // Validate stock quantity
        if (inventory.getStockLevel() >= quantity) {
            return true;
        }

        return false;
    }


// 1. Set Up the Controller Class:
//    - Annotate the class with `@RestController` to indicate that this is a REST controller, which handles HTTP requests and responses.
//    - Use `@RequestMapping("/inventory")` to set the base URL path for all methods in this controller. All endpoints related to inventory will be prefixed with `/inventory`.


// 2. Autowired Dependencies:
//    - Autowire necessary repositories and services:
//      - `ProductRepository` will be used to interact with product data (i.e., finding, updating products).
//      - `InventoryRepository` will handle CRUD operations related to the inventory.
//      - `ServiceClass` will help with the validation logic (e.g., validating product IDs and inventory data).


// 3. Define the `updateInventory` Method:
//    - This method handles HTTP PUT requests to update inventory for a product.
//    - It takes a `CombinedRequest` (containing `Product` and `Inventory`) in the request body.
//    - The product ID is validated, and if valid, the inventory is updated in the database.
//    - If the inventory exists, update it and return a success message. If not, return a message indicating no data available.


// 4. Define the `saveInventory` Method:
//    - This method handles HTTP POST requests to save a new inventory entry.
//    - It accepts an `Inventory` object in the request body.
//    - It first validates whether the inventory already exists. If it exists, it returns a message stating so. If it doesn’t exist, it saves the inventory and returns a success message.


// 5. Define the `getAllProducts` Method:
//    - This method handles HTTP GET requests to retrieve products for a specific store.
//    - It uses the `storeId` as a path variable and fetches the list of products from the database for the given store.
//    - The products are returned in a `Map` with the key `"products"`.


// 6. Define the `getProductName` Method:
//    - This method handles HTTP GET requests to filter products by category and name.
//    - If either the category or name is `"null"`, adjust the filtering logic accordingly.
//    - Return the filtered products in the response with the key `"product"`.


// 7. Define the `searchProduct` Method:
//    - This method handles HTTP GET requests to search for products by name within a specific store.
//    - It uses `name` and `storeId` as parameters and searches for products that match the `name` in the specified store.
//    - The search results are returned in the response with the key `"product"`.


// 8. Define the `removeProduct` Method:
//    - This method handles HTTP DELETE requests to delete a product by its ID.
//    - It first validates if the product exists. If it does, it deletes the product from the `ProductRepository` and also removes the related inventory entry from the `InventoryRepository`.
//    - Returns a success message with the key `"message"` indicating successful deletion.


// 9. Define the `validateQuantity` Method:
//    - This method handles HTTP GET requests to validate if a specified quantity of a product is available in stock for a given store.
//    - It checks the inventory for the product in the specified store and compares it to the requested quantity.
//    - If sufficient stock is available, return `true`; otherwise, return `false`.

}
