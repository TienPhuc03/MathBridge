package com.mathbridge.repository;

import com.mathbridge.entity.KetQuaHocTap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KetQuaHocTapRepository extends JpaRepository<KetQuaHocTap, String> {

    Optional<KetQuaHocTap> findFirstByIdHsAndIdLh(String idHs, String idLh);
}

