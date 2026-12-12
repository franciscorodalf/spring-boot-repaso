package ies.puesto.discos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ies.puesto.discos.entity.DiscoEntity;
import java.util.List;

public interface IDiscoJpaRepository extends JpaRepository<DiscoEntity, Long> {

    List<DiscoEntity> findByTituloDiscoContainingOrderByIdDiscoAsc(String tituloDisco);

    List<DiscoEntity> findAllByOrderByIdDiscoAsc();


}
