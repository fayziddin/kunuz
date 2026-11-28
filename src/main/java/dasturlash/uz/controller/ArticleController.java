package dasturlash.uz.controller;

import dasturlash.uz.dto.ArticleDTO;
import dasturlash.uz.dto.ArticleStatusDTO;
import dasturlash.uz.mapper.ArticleShortInfoMapper;
import dasturlash.uz.service.ArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/article")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService service;

    // 1. CREATE (Moderator) status(NotPublished)
    // Request: (title,description,content,imageId, regionId, categoryList[], sectionList[] )
    // Response: ArticleInfoDTO
    @PostMapping("")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<ArticleDTO> create(@Valid @RequestBody ArticleDTO request) {
        return ResponseEntity.ok(service.create(request));
    }

    // 2. Update (Moderator (status to not publish)) (remove old image)
    // Request: (title,description,content,imageId, regionId, categoryList[], sectionList[])
    // Response: ArticleInfoDTO
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<ArticleDTO> update(@Valid @RequestBody ArticleDTO request,
                                             @PathVariable String id) {
        return ResponseEntity.ok(service.update(id, request));
    }

    // 3. Delete Article (MODERATOR)
    // Request: id
    // Response: "Message"
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MODERATOR')")
    public ResponseEntity<Boolean> delete(@PathVariable String id) {
        return ResponseEntity.ok(service.delete(id));
    }

    // 4. Change status by id (PUBLISHER) (publish,not_publish)
    // Request: id, (status)
    // Response: "Message"
    @PatchMapping("/{id}/status")
    public ResponseEntity<Boolean> changeStatus(@PathVariable String id,
                                                @Valid @RequestBody ArticleStatusDTO request) {
        return ResponseEntity.ok(service.changeStatus(id, request));
    }

    // 5. Get Last N Article By sectionId  ordered_by_created_date desc
    //         (Berilgan section (bo'lim) bo'yicha oxirgi N-ta published bo'lgan article ni return qiladi.)
    //                 (Pagination bilan ishlaydigan qilish kerak)
    // ArticleShortInfo
    @GetMapping("/by-section")
    public ResponseEntity<PageImpl<ArticleShortInfoMapper>> getBySectionId(@RequestParam(value = "section_id") Integer sectionId,
                                                                           @RequestParam(value = "page", defaultValue = "1") Integer page,
                                                                           @RequestParam(value = "size", defaultValue = "50") Integer size) {
        return ResponseEntity.ok(service.getBySectionId(sectionId, page - 1, size));
    }
}
