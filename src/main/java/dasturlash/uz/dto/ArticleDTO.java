package dasturlash.uz.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ArticleDTO {
    // title,description,content,imageId, regionId, categoryList[], sectionList[]
    private String id;

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Content is required")
    private String content;

    @JsonProperty("image_id")
    private String imageId;

    @NotNull(message = "Region is required")
    @JsonProperty("region_id")
    private Integer regionId;

    @NotNull(message = "ReadTime required")
    @JsonProperty("read_time")
    private Integer readTime; // in second

    @NotNull(message = "category_list is required")
    @JsonProperty("category_list")
    private Integer[] categoryList;

    @NotEmpty(message = "section_list is required")
    @JsonProperty("section_list")
    private Integer[] sectionList;
}
