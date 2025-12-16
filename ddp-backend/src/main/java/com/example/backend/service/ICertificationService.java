package com.example.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.backend.common.model.PageResult;
import com.example.backend.entity.Certification;
import com.example.backend.entity.vo.certification.CertificationVO;

import java.util.List;

public interface ICertificationService extends IService<Certification> {
    Boolean add(Certification certification);
    Boolean edit(Certification certification);
    Boolean batchDel(List<Integer> ids);
    PageResult<List<CertificationVO>> page(Integer pageNum, Integer pageSize, String name, String status);

    Boolean audit(Certification certification);
}