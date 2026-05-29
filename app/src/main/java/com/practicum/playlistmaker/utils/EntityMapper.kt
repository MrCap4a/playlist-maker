package com.practicum.playlistmaker.utils

interface EntityMapper<DomainType, EntityType> {
    fun toEntity(domain: DomainType): EntityType
    fun toDomain(entity: EntityType): DomainType

    fun toEntityList(domainList: List<DomainType>): List<EntityType> {
        return domainList.map { toEntity(it) }
    }

    fun toDomainList(entityList: List<EntityType>): List<DomainType> {
        return entityList.map { toDomain(it) }
    }
}

interface SingleDirectionMapper<FromType, ToType> {
    fun map(from: FromType): ToType

    fun mapList(fromList: List<FromType>): List<ToType> {
        return fromList.map { map(it) }
    }
}
