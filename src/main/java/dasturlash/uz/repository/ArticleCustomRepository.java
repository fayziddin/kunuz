package dasturlash.uz.repository;

import dasturlash.uz.dto.ArticleFilterDTO;
import dasturlash.uz.entity.ArticleEntity;
import dasturlash.uz.enums.ProfileRoleEnum;
import dasturlash.uz.util.SecurityUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ArticleCustomRepository {
    @Autowired
    private EntityManager entityManager;

    public PageImpl<ArticleEntity> filter(ArticleFilterDTO filterDTO,
                                          PageRequest pageRequest,
                                          ProfileRoleEnum role){
        StringBuilder selectQueryBuilder = new StringBuilder(
                "select a from ArticleEntity as a ");
        StringBuilder countQueryBuilder = new StringBuilder(
                "Select count(a) from ArticleEntity as a ");

        StringBuilder conditionBuilder = new StringBuilder(" where a.visible = true ");
        StringBuilder orderBuilder = new StringBuilder("");

        Map<String, Object> params = new HashMap<>();
        // Add filter values to condition
        // Get 'PUBLISHED' articles for 'ROLE_USER'
        if(role.equals(ProfileRoleEnum.ROLE_USER)){
            conditionBuilder.append(" and a.status = 'PUBLISHED' ");
        }
        // For ROLE_MODERATOR get articles created by current profile
        if(role.equals(ProfileRoleEnum.ROLE_MODERATOR)){
            conditionBuilder.append(" and a.moderatorId = " + SecurityUtil.getCurrentUserId() + " ");
        }
        if(filterDTO.getCategoryId() != null){
            selectQueryBuilder.append(" inner join ArticleCategoryEntity as a_c on a.id = a_c.articleId ");
            conditionBuilder.append(" and a_c.categoryId = :categoryId ");
            params.put("categoryId", filterDTO.getCategoryId());
        }
        if(filterDTO.getSectionId() != null){
            selectQueryBuilder.append(" inner join ArticleSectionEntity as a_s on a.id = a_s.articleId ");
            conditionBuilder.append(" and a_s.sectionId = :sectionId ");
            params.put("sectionId", filterDTO.getSectionId());
        }
        if (filterDTO.getExceptIds() != null) {
            conditionBuilder.append(" and a.id not in :ids ");
            params.put("ids", filterDTO.getExceptIds());
        }
        if (filterDTO.getTitle() != null) {
            conditionBuilder.append(" and a.title = :title ");
            params.put("title", filterDTO.getTitle());
        }
        if (filterDTO.getRegionId() != null) {
            conditionBuilder.append(" and a.regionId = :regionId ");
            params.put("regionId", filterDTO.getRegionId());
        }
        if (filterDTO.getCreatedDateFrom() != null) {
            conditionBuilder.append(" and a.createdDate > :crDateFrom ");
            params.put("crDateFrom", filterDTO.getCreatedDateFrom());
        }
        if (filterDTO.getCreatedDateTo() != null) {
            conditionBuilder.append(" and a.createdDate < :crDateTo ");
            params.put("crDateTo", filterDTO.getCreatedDateTo());
        }
        if (filterDTO.getPublishedDateFrom() != null) {
            conditionBuilder.append(" and a.publishedDate > :pubDateFrom ");
            params.put("pubDateFrom", filterDTO.getPublishedDateFrom());
        }
        if (filterDTO.getPublishedDateTo() != null) {
            conditionBuilder.append(" and a.publishedDate < :pubDateTo ");
            params.put("pubDateTo", filterDTO.getPublishedDateTo());
        }
        if (filterDTO.getModeratorId() != null) {
            conditionBuilder.append(" and a.moderatorId = :moderatorId ");
            params.put("moderatorId", filterDTO.getModeratorId());
        }
        if (filterDTO.getPublisherId() != null) {
            conditionBuilder.append(" and a.publisherId = :publisherId ");
            params.put("publisherId", filterDTO.getPublisherId());
        }
        if (filterDTO.getStatus() != null) {
            conditionBuilder.append(" and a.status = :status ");
            params.put("status", filterDTO.getStatus());
        }

        selectQueryBuilder.append(conditionBuilder);
        countQueryBuilder.append(conditionBuilder);
        // Construct order statement
        for (Sort.Order order : pageRequest.getSort()) {
            orderBuilder.append(order.getProperty() + " " + order.getDirection());
        }
        if(!orderBuilder.isEmpty()){
            selectQueryBuilder.append(" order by " + orderBuilder);
        }

        Query selectQuery = entityManager.createQuery(selectQueryBuilder.toString());
        Query countQuery = entityManager.createQuery(countQueryBuilder.toString());

        selectQuery.setFirstResult(pageRequest.getPageNumber() * pageRequest.getPageSize()); // offset
        selectQuery.setMaxResults(pageRequest.getPageSize()); // limit

        for (Map.Entry<String, Object> entry : params.entrySet()) {
            selectQuery.setParameter(entry.getKey(), entry.getValue());
            countQuery.setParameter(entry.getKey(), entry.getValue());
        }
        List<ArticleEntity> entityList = selectQuery.getResultList();
        Long totalItems = (Long) countQuery.getSingleResult();

        return new PageImpl<>(entityList, pageRequest, totalItems);
    }
}
