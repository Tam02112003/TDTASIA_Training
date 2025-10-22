package unit.tdtasia.demo.dto;

import lombok.Data;

@Data
public class ProductUpdateRequest {
    private String name;
    private String description;
    private String imgUrl;
}
