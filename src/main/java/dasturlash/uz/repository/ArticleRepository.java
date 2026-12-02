package dasturlash.uz.repository;

import dasturlash.uz.entity.ArticleEntity;
import dasturlash.uz.mapper.ArticleShortInfoMapper;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ArticleRepository extends CrudRepository<ArticleEntity, String> {
    Optional<ArticleEntity> findByIdAndVisibleTrue(String id);

    @Transactional
    @Modifying
    @Query("update ArticleEntity set visible = false where id = ?1")
    int updateVisibleById(String id);

    @Transactional
    @Modifying
    @Query("update ArticleEntity set status = :status where id = :id and visible = true")
    int updateStatusById(@Param("id") String id, @Param("status") String status);

    @Query("select a.id as id, a.title as title, a.description as description, a.imageId as imageId, a.publishedDate as publishedDate " +
            "from ArticleEntity as a " +
            "inner join ArticleSectionEntity as s on s.articleId = a.id " +
            "where s.sectionId = :sectionId " +
            "and a.visible = true " +
            "and a.status = 'PUBLISHED' " +
            "and a.id not in :ids")
    Page<ArticleShortInfoMapper> findBySectionAndNotIn(@Param("sectionId") Integer sectionId,
                                                       @Param("ids") String[] ids,
                                                       PageRequest pageRequest);

    @Query("select a.id as id, a.title as title, a.description as description, a.imageId as imageId, a.publishedDate as publishedDate " +
            "from ArticleEntity as a " +
            "where a.visible = true " +
            "and a.status = 'PUBLISHED' " +
            "and a.id not in :ids")
    Page<ArticleShortInfoMapper> findByIdNotIn(@Param("ids") String[] ids, PageRequest pageRequest);

    @Query("select a.id as id, a.title as title, a.description as description, a.imageId as imageId, a.publishedDate as publishedDate " +
            "from ArticleEntity as a " +
            "inner join ArticleCategoryEntity as c on c.articleId = a.id " +
            "where c.categoryId = :categoryId " +
            "and a.visible = true " +
            "and a.status = 'PUBLISHED' ")
    Page<ArticleShortInfoMapper> findByCategoryId(@Param("categoryId") Integer categoryId, PageRequest pageRequest);

    @Query("select a.id as id, a.title as title, a.description as description, a.imageId as imageId, a.publishedDate as publishedDate " +
            "from ArticleEntity as a " +
            "where a.regionId = :regionId " +
            "and a.visible = true " +
            "and a.status = 'PUBLISHED' ")
    Page<ArticleShortInfoMapper> findByRegionId(@Param("regionId") Integer regionId, PageRequest pageRequest);
}
