package search.service;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.core.query.TextQuery;
import org.springframework.stereotype.Component;
import search.dto.request.SearchFilterRequest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class TitleSearchQueryBuilder {

    public Query buildDataQuery(SearchFilterRequest filter, Pageable pageable) {
        Query query = buildBaseQuery(filter, true);
        applySummaryProjection(query);
        query.with(pageable);
        return query;
    }

    public Query buildCountQuery(SearchFilterRequest filter) {
        return buildBaseQuery(filter, false);
    }

    public Query buildTrendingQuery(int limit) {
        Query query = new Query()
                .with(Sort.by(
                        Sort.Order.desc("searchPopularityCount"),
                        Sort.Order.desc("averageRatingRecent")
                ))
                .limit(limit);
        applySummaryProjection(query);
        return query;
    }

    public Query buildAutocompleteQuery(String cleanPrefix, int limit) {
        String escapedRegex = "^" + Pattern.quote(cleanPrefix);
        Query query = new Query(Criteria.where("localizedTitle").regex(escapedRegex, "i"))
                .with(Sort.by(Sort.Order.asc("localizedTitle")))
                .limit(limit);
        query.fields().include("localizedTitle");
        return query;
    }

    private Query buildBaseQuery(SearchFilterRequest filter, boolean applySort) {
        boolean hasTextQuery = filter.query() != null && !filter.query().isBlank();

        Query query;
        if (hasTextQuery) {
            TextCriteria textCriteria = TextCriteria.forDefaultLanguage()
                    .matching(filter.query().trim());
            TextQuery textQuery = TextQuery.queryText(textCriteria);
            if (applySort && filter.sortBy() == SearchFilterRequest.SortBy.RELEVANCE) {
                textQuery.sortByScore();
            }
            query = textQuery;
        } else {
            query = new Query();
        }

        List<Criteria> criteriaList = new ArrayList<>();

        // 1. Equality (E) - Alinhado aos índices compostos
        if (filter.type() != null) {
            criteriaList.add(Criteria.where("type").is(filter.type()));
        }
        if (filter.genreSlug() != null && !filter.genreSlug().isBlank()) {
            criteriaList.add(Criteria.where("genres.slug").is(filter.genreSlug().trim().toLowerCase(Locale.ROOT)));
        }
        if (filter.ageRating() != null && !filter.ageRating().isBlank()) {
            criteriaList.add(Criteria.where("ageRating").is(filter.ageRating().trim().toUpperCase(Locale.ROOT)));
        }

        // 2. Range (R)
        if (filter.releaseYearFrom() != null || filter.releaseYearTo() != null) {
            LocalDate startDate = filter.releaseYearFrom() != null
                    ? LocalDate.of(filter.releaseYearFrom(), 1, 1)
                    : LocalDate.of(1888, 1, 1);
            LocalDate endDate = filter.releaseYearTo() != null
                    ? LocalDate.of(filter.releaseYearTo(), 12, 31)
                    : LocalDate.now().plusYears(10);

            criteriaList.add(Criteria.where("releaseDate").gte(startDate).lte(endDate));
        }

        if (!criteriaList.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(criteriaList));
        }

        // 3. Sort (S)
        if (applySort && (!hasTextQuery || filter.sortBy() != SearchFilterRequest.SortBy.RELEVANCE)) {
            query.with(resolveSort(filter.sortBy()));
        }

        return query;
    }

    private Sort resolveSort(SearchFilterRequest.SortBy sortBy) {
        return switch (sortBy) {
            case RELEVANCE, POPULARITY -> Sort.by(
                    Sort.Order.desc("searchPopularityCount"),
                    Sort.Order.desc("averageRating")
            );
            case RATING -> Sort.by(
                    Sort.Order.desc("averageRating"),
                    Sort.Order.desc("totalVotes")
            );
            case RELEASE_DATE_DESC -> Sort.by(Sort.Order.desc("releaseDate"));
        };
    }

    // Exclui arrays pesados nas listagens para reduzir consumo
    private void applySummaryProjection(Query query) {
        query.fields()
                .exclude("seasons")
                .exclude("credits")
                .exclude("searchableParticipants");
    }
}
