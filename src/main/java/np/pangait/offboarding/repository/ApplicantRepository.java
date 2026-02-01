package np.pangait.offboarding.repository;

import np.pangait.offboarding.entity.Applicant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicantRepository extends JpaRepository<Applicant, Long> {

}