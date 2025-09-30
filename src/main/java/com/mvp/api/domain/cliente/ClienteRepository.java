package com.mvp.api.domain.cliente;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    @Query("""
        select c from Cliente c
        where (:q is null or trim(:q) = '' or upper(c.nome) like upper(concat('%', :q, '%'))
               or upper(c.email) like upper(concat('%', :q, '%')))
        """)
    Page<Cliente> search(@Param("q") String q, Pageable pageable);
}
