package dasturlash.uz.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import dasturlash.uz.enums.ArticleStatusEnum;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class ArticleFilterDTO {

    @JsonProperty("category_id")
    private Integer categoryId;

    @JsonProperty("section_id")
    private Integer sectionId;

    @JsonProperty("except_ids")
    private List<String> exceptIds;

    private String title;

    @JsonProperty("region_id")
    private Integer regionId;

    @JsonProperty("crated_date_from")
    private LocalDate createdDateFrom;

    @JsonProperty("created_date_to")
    private LocalDate createdDateTo;

    @JsonProperty("published_date_from")
    private LocalDate publishedDateFrom;

    @JsonProperty("published_date_to")
    private LocalDate publishedDateTo;

    @JsonProperty("moderator_id")
    private Long moderatorId;

    @JsonProperty("publisher_id")
    private Long publisherId;

    private ArticleStatusEnum status;
}
