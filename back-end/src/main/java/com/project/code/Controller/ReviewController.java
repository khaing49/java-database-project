package com.project.code.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.project.code.Repo.ReviewRepository;
import com.project.code.Repo.CustomerRepository;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import com.project.code.Model.Review;
import com.project.code.Model.Customer;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private CustomerRepository customerRepository;

    @GetMapping("/{storeId}/{productId}")
    public Map<String, Object> getReviews(
            @PathVariable long storeId,
            @PathVariable long productId) {

        // Fetch reviews by store ID and product ID
        List<Review> reviewList =
                reviewRepository.findByStoreIdAndProductId(
                        storeId,
                        productId
                );

        // List for filtered reviews
        List<Map<String, Object>> reviews = new ArrayList<>();

        // Filter required fields
        for (Review review : reviewList) {

            Map<String, Object> reviewData = new HashMap<>();

            // Get customer
            Customer customer = customerRepository
                    .findById(review.getCustomerId())
                    .orElse(null);

            // Add comment
            reviewData.put("comment", review.getComment());

            // Add rating
            reviewData.put("rating", review.getRating());

            // Add customer name
            if (customer != null) {
                reviewData.put("customerName", customer.getName());
            } else {
                reviewData.put("customerName", "Unknown");
            }

            reviews.add(reviewData);
        }

        // Response map
        Map<String, Object> response = new HashMap<>();

        // Add reviews to response
        response.put("reviews", reviews);

        return response;
    }



// 1. Set Up the Controller Class:
//    - Annotate the class with `@RestController` to designate it as a REST controller for handling HTTP requests.
//    - Map the class to the `/reviews` URL using `@RequestMapping("/reviews")`.


 // 2. Autowired Dependencies:
//    - Inject the following dependencies via `@Autowired`:
//        - `ReviewRepository` for accessing review data.
//        - `CustomerRepository` for retrieving customer details associated with reviews.


// 3. Define the `getReviews` Method:
//    - Annotate with `@GetMapping("/{storeId}/{productId}")` to fetch reviews for a specific product in a store by `storeId` and `productId`.
//    - Accept `storeId` and `productId` via `@PathVariable`.
//    - Fetch reviews using `findByStoreIdAndProductId()` method from `ReviewRepository`.
//    - Filter reviews to include only `comment`, `rating`, and the `customerName` associated with the review.
//    - Use `findById(review.getCustomerId())` from `CustomerRepository` to get customer name.
//    - Return filtered reviews in a `Map<String, Object>` with key `reviews`.

    
   
}
