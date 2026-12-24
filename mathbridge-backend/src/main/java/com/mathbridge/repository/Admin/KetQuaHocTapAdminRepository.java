package com.mathbridge.repository.Admin;

import com.mathbridge.entity.KetQuaHocTap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KetQuaHocTapAdminRepository extends JpaRepository<KetQuaHocTap, String> {

    List<KetQuaHocTap> findByIdHs(String idHs);
    List<KetQuaHocTap> findByIdLh(String idLh);
}
