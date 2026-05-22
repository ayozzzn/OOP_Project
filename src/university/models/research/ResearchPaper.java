package university.models.research;

import university.enums.Format;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class ResearchPaper implements Serializable, Comparable<ResearchPaper> {
    private static final long serialVersionUID = 1L;
    private static int idCounter = 1;
    
    private final String id;
    private String title;
    private List<Researcher> authors;
    private int citations;
    private String journal;
    private int pages;
    private LocalDate publishDate;
    private String doi;

    public ResearchPaper(String title, String journal, int pages, LocalDate publishDate, String doi) {
        this.id = "PUB-" + String.format("%04d", idCounter++);
        this.title = title;
        this.journal = journal;
        this.pages = pages;
        this.publishDate = publishDate;
        this.doi = doi;
        this.authors = new ArrayList<>();
        this.citations = 0;
    }

    public String getCitation(Format format) {
        String authorStr = buildAuthorString();
        if (format == Format.BIBTEX) {
            return String.format("@article{%s%d,%n  title={%s},%n  author={%s},%n  journal={%s},%n  year={%d},%n  pages={%d},%n  doi={%s}%n}",
                title.replaceAll("\\s+", "").toLowerCase().substring(0, Math.min(8, title.length())),
                publishDate.getYear(), title, authorStr, journal, publishDate.getYear(), pages, doi);
        }
        return String.format("%s (%d). \"%s\". %s, pp. %d. DOI: %s", authorStr, publishDate.getYear(), title, journal, pages, doi);
    }

    private String buildAuthorString() {
        if (authors.isEmpty()) return "Unknown";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < authors.size(); i++) {
            sb.append(authors.get(i).toString());
            if (i < authors.size() - 1) sb.append(", ");
        }
        return sb.toString();
    }

    public void addCitation() { citations++; }
    public void addAuthor(Researcher author) { authors.add(author); }
    
    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public List<Researcher> getAuthors() { return List.copyOf(authors); }
    public int getCitations() { return citations; }
    public void setCitations(int citations) { this.citations = citations; }
    public String getJournal() { return journal; }
    public int getPages() { return pages; }
    public LocalDate getPublishDate() { return publishDate; }
    public String getDoi() { return doi; }
    public int getLength() { return pages; }
    
    @Override
    public int compareTo(ResearchPaper other) { return Integer.compare(other.citations, this.citations); }
    
    public static final Comparator<ResearchPaper> BY_TITLE = Comparator.comparing(p -> p.title.toLowerCase());
    public static final Comparator<ResearchPaper> BY_DATE = Comparator.comparing(ResearchPaper::getPublishDate).reversed();
    public static final Comparator<ResearchPaper> BY_CITATIONS = Comparator.comparingInt(ResearchPaper::getCitations).reversed();
    public static final Comparator<ResearchPaper> BY_PAGES = Comparator.comparingInt(ResearchPaper::getPages).reversed();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResearchPaper)) return false;
        return Objects.equals(id, ((ResearchPaper) o).id);
    }
    @Override
    public int hashCode() { return Objects.hash(id); }
    @Override
    public String toString() {
        return String.format("[%s] \"%s\" - %s (%d) | Citations: %d", id, title, journal, publishDate.getYear(), citations);
    }
}