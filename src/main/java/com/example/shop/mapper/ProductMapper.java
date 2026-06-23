package com.example.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.shop.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
    
    @Select("<script>" +
            "SELECT * FROM product WHERE status = 1 " +
            "<if test='keyword != null and keyword != \"\"'>AND title LIKE CONCAT('%', #{keyword}, '%')</if> " +
            "<if test='categoryId != null'>AND category_id = #{categoryId}</if> " +
            "<if test='sort == \"price_asc\"'>ORDER BY price ASC</if>" +
            "<if test='sort == \"price_desc\"'>ORDER BY price DESC</if>" +
            "<if test='sort == null or sort == \"\" or sort == \"newest\"'>ORDER BY create_time DESC</if>" +
            "</script>")
    IPage<Product> selectPageWithQuery(IPage<Product> page, 
                                        @Param("keyword") String keyword, 
                                        @Param("categoryId") Integer categoryId,
                                        @Param("sort") String sort);
}
