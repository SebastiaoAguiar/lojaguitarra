package br.unitins.lojaguitarra.model.converterjpa;

import br.unitins.lojaguitarra.model.Perfil;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PerfilConverter implements AttributeConverter<Perfil, Integer> {

    @Override
    public Integer convertToDatabaseColumn(Perfil perfil) {
        if (perfil == null) {
            return null;
        }
        return perfil.getId();
    }

    @Override
    public Perfil convertToEntityAttribute(Integer id) {
        if (id == null) {
            return null;
        }
        return Perfil.valueOf(id);
    }
}
