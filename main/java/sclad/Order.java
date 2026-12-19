package sclad;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Order {
    private int ord_id;
    Type type;
    int quantity;
}
