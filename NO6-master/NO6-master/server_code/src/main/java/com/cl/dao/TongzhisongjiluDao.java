package com.cl.dao;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;
import com.cl.entity.TongzhisongjiluEntity;
import com.cl.entity.view.TongzhisongjiluView;
import com.cl.entity.view.TongzhisongjiluView;
import org.apache.ibatis.annotations.Param;

/**
 * 通知发送记录
 * 
 * @author 
 * @email 
 * @date 2025-03-27 15:44:15
 */
public interface TongzhisongjiluDao extends BaseMapper<TongzhisongjiluEntity> {
	
	List<TongzhisongjiluView> selectListView(Pagination page, @Param("ew") Wrapper<TongzhisongjiluEntity> wrapper);
    
    List<TongzhisongjiluView> selectListView(@Param("ew") Wrapper<TongzhisongjiluEntity> wrapper);

    TongzhisongjiluView selectView(@Param("ew") Wrapper<TongzhisongjiluEntity> wrapper);
    
    List<Map<String, Object>> selectValue(@Param("params") Map<String, Object> params, @Param("ew") Wrapper<TongzhisongjiluEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(@Param("params") Map<String, Object> params, @Param("ew") Wrapper<TongzhisongjiluEntity> wrapper);

    List<Map<String, Object>> selectGroup(@Param("params") Map<String, Object> params, @Param("ew") Wrapper<TongzhisongjiluEntity> wrapper);
}