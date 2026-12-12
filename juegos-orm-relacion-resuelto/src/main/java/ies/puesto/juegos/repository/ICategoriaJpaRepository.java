package ies.puesto.juegos.repository;

import ies.puesto.juegos.entity.CategoriaEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ICategoriaJpaRepository extends JpaRepository<CategoriaEntity, Long> {

    List<CategoriaEntity> findAllByOrderByIdCategoriaAsc();
}
