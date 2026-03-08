package com.cl.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.lang.reflect.InvocationTargetException;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.beanutils.BeanUtils;
import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.enums.FieldFill;
import com.baomidou.mybatisplus.enums.IdType;

/**
 * 通知发送记录
 * 数据库通用操作实体类
 */
@TableName("tongzhisongjilu")
public class TongzhisongjiluEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;

	public TongzhisongjiluEntity() {
		
	}
	
	public TongzhisongjiluEntity(T t) {
		try {
			BeanUtils.copyProperties(this, t);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * 主键id
	 */
	@TableId(type = IdType.AUTO)
	private Long id;
	/**
	 * 通知编号
	 */
	private String tongzhibianhao;
	
	/**
	 * 通知id
	 */
	private Long tongzhiid;
	
	/**
	 * 账号
	 */
	private String zhanghao;
	
	/**
	 * 手机
	 */
	private String shouji;
	
	/**
	 * 通知类型(1:预约成功, 2:就诊前一天, 3:就诊前一小时)
	 */
	private String tongzhileixing;
	
	/**
	 * 发送状态(0:待发送, 1:发送成功, 2:发送失败)
	 */
	private String songzhuangtai;
	
	/**
	 * 失败次数
	 */
	private Integer shibaicishu;
	
	/**
	 * 最大重试次数
	 */
	private Integer maxshibaicishu;
	
	/**
	 * 最后发送时间
	 */
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat	
	private Date zuihousongshijian;
	
	/**
	 * 失败原因
	 */
	private String shibaiyuanyin;
	
	/**
	 * 备注
	 */
	private String beizhu;
	
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addtime;

	public Date getAddtime() {
		return addtime;
	}
	public void setAddtime(Date addtime) {
		this.addtime = addtime;
	}
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}
	public String getTongzhibianhao() {
		return tongzhibianhao;
	}

	public void setTongzhibianhao(String tongzhibianhao) {
		this.tongzhibianhao = tongzhibianhao;
	}
	public Long getTongzhiid() {
		return tongzhiid;
	}

	public void setTongzhiid(Long tongzhiid) {
		this.tongzhiid = tongzhiid;
	}
	public String getZhanghao() {
		return zhanghao;
	}

	public void setZhanghao(String zhanghao) {
		this.zhanghao = zhanghao;
	}
	public String getShouji() {
		return shouji;
	}

	public void setShouji(String shouji) {
		this.shouji = shouji;
	}
	public String getTongzhileixing() {
		return tongzhileixing;
	}

	public void setTongzhileixing(String tongzhileixing) {
		this.tongzhileixing = tongzhileixing;
	}
	public String getSongzhuangtai() {
		return songzhuangtai;
	}

	public void setSongzhuangtai(String songzhuangtai) {
		this.songzhuangtai = songzhuangtai;
	}
	public Integer getShibaicishu() {
		return shibaicishu;
	}

	public void setShibaicishu(Integer shibaicishu) {
		this.shibaicishu = shibaicishu;
	}
	public Integer getMaxshibaicishu() {
		return maxshibaicishu;
	}

	public void setMaxshibaicishu(Integer maxshibaicishu) {
		this.maxshibaicishu = maxshibaicishu;
	}
	public Date getZuihousongshijian() {
		return zuihousongshijian;
	}

	public void setZuihousongshijian(Date zuihousongshijian) {
		this.zuihousongshijian = zuihousongshijian;
	}
	public String getShibaiyuanyin() {
		return shibaiyuanyin;
	}

	public void setShibaiyuanyin(String shibaiyuanyin) {
		this.shibaiyuanyin = shibaiyuanyin;
	}
	public String getBeizhu() {
		return beizhu;
	}

	public void setBeizhu(String beizhu) {
		this.beizhu = beizhu;
	}
}