package com.wsm.repository;

import com.wsm.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    @Query("SELECT a FROM Address a WHERE a.provinceId = :provinceId")
    List<Address> findByProvinceId(@Param("provinceId") Integer provinceId);

    @Query("SELECT a FROM Address a WHERE a.provinceId = :provinceId AND a.districtId = :districtId")
    List<Address> findByProvinceAndDistrict(
        @Param("provinceId") Integer provinceId,
        @Param("districtId") Integer districtId);
}
