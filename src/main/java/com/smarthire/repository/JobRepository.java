package com.smarthire.repository;
import com.smarthire.entity.Company;
import com.smarthire.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByCompany(Company company);
    @Query("SELECT j FROM Job j WHERE " +
           "(:technology IS NULL OR LOWER(j.technology) LIKE LOWER(CONCAT('%',:technology,'%'))) AND " +
           "(:experience IS NULL OR LOWER(j.experience) LIKE LOWER(CONCAT('%',:experience,'%'))) AND " +
           "(:industry   IS NULL OR LOWER(j.industry)   LIKE LOWER(CONCAT('%',:industry,'%')))   AND " +
           "(:location   IS NULL OR LOWER(j.location)   LIKE LOWER(CONCAT('%',:location,'%')))   AND " +
           "(:minSalary  IS NULL OR j.salary >= :minSalary) AND " +
           "(:maxSalary  IS NULL OR j.salary <= :maxSalary) " +
           "ORDER BY j.createdAt DESC")
    List<Job> searchJobs(@Param("technology") String technology,
                         @Param("experience") String experience,
                         @Param("industry")   String industry,
                         @Param("location")   String location,
                         @Param("minSalary")  Double minSalary,
                         @Param("maxSalary")  Double maxSalary);
}
