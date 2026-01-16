package com.resource.system.modules.resource.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.resource.system.modules.resource.entity.Resource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ResourceMapper extends BaseMapper<Resource> {

    @Select("SELECT * FROM resource_base WHERE id = #{id} AND deleted = 0")
    @ResultMap("BaseResultMap")
    Resource selectById(@Param("id") Long id);

    @Select("SELECT * FROM resource_base WHERE deleted = 0")
    @ResultMap("BaseResultMap")
    List<Resource> selectAll();

    @Select("SELECT * FROM resource_base WHERE resource_type = #{type} AND deleted = 0")
    @ResultMap("BaseResultMap")
    List<Resource> selectByType(@Param("type") String type);

    int insertWithTypeHandler(Resource entity);

    int updateByIdWithTypeHandler(Resource entity);
}
