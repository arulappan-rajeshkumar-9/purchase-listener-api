package com.shi.purchase.bancs.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.repository.JpaRepository;

public class ShiAbstractDAO<T> {

	protected JpaRepository<T, Long> repository;

	public ShiAbstractDAO( JpaRepository<T, Long> repository ) {

		this.repository = repository;
	}

	protected Optional<T> find( Long id ) {

		return this.repository.findById( id );
	}

	
	public List<T> findAll() {

		return this.repository.findAll();
	}

	public List<T> findAll( List<Long> ids ) {

		return this.repository.findAllById( ids );
	}

	public Optional<T> find( T obj ) {

		return this.repository.findOne( Example.of( obj ) );
	}

	protected List<T> findAll( T obj ) {

		return this.repository.findAll( Example.of( obj ) );
	}

	public List<T> findAll( T obj, Sort sort ) {

		return this.repository.findAll( Example.of( obj ), sort );
	}

	public List<T> saveAll( List<T> list ) {

		return this.repository.saveAll( list );
	}

	public boolean save( T entity ) {

		return saveAndReturn( entity ) != null;
	}

	public void deleteById( Long id ) {

		this.repository.deleteById( id );
	}

	public void delete( T obj ) {

		this.repository.delete( obj );
	}

	public void deleteInBatch( List<T> list ) {

		this.repository.deleteAllInBatch( list );
	}

	public Sort sortByColumn( Direction direction, String columnName ) {

		return Sort.by( direction, columnName );
	}


	public void deleteAll() {

		this.repository.deleteAllInBatch();
	}

	public T saveAndReturn( T entity ) {

		return this.repository.save( entity );
	}

	protected Page<T> findAll( T obj, Pageable pageIndex ) {

		return this.repository.findAll( Example.of( obj ), pageIndex );
	}

	public boolean isIdExists( Long id ) {

		return this.repository.existsById( id );
	}
}
