package utils;

import java.util.List;
import model.Product;

public class UserSegmentation {

    private UserSegmentation() {
    }

    public static String segmentFromViewed(List<Product> viewedProducts) {
        if (viewedProducts == null || viewedProducts.isEmpty()) {
            return "Unknown";
        }

        double avg = 0;
        int count = 0;
        for (Product p : viewedProducts) {
            if (p == null) {
                continue;
            }
            avg += p.getPrice();
            count++;
        }

        if (count == 0) {
            return "Unknown";
        }

        avg = avg / count;

        if (avg < 5_000_000) {
            return "Low income";
        }
        if (avg <= 15_000_000) {
            return "Middle income";
        }
        return "High income";
    }
}

