package unit.tdtasia.demo.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductRequest {
    private String name;
    private String description;
    private String imgUrl;
    private String owner;

}
