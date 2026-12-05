package search.mapper;

import org.mapstruct.Mapper;
import search.dto.response.TitleDetailResponse;
import search.dto.response.TitleSummaryResponse;
import search.model.TitleDocument;

@Mapper(componentModel = "spring")
public interface TitleMapper {

    TitleSummaryResponse toSummaryResponse(TitleDocument document);

    TitleDetailResponse toDetailResponse(TitleDocument document);
}
