package com.cl.entity.view;

import com.cl.entity.TongzhisongjiluEntity;

import com.baomidou.mybatisplus.annotations.TableName;
import org.apache.commons.beanutils.BeanUtils;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;

import java.io.Serializable;
import com.cl.utils.EncryptUtil;
 

/**
 * 通知发送记录
 * 后端返回视图实体辅助类   
 */
@TableName("tongzhisongjilu")
public class TongzhisongjiluView  extends TongzhisongjiluEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	public TongzhisongjiluView(){}
 
	public TongzhisongjiluView(TongzhisongjiluEntity tongzhisongjiluEntity){
		try {
			BeanUtils.copyProperties(this, tongzhisongjiluEntity);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
	}
}