package backend.Kwote.entities;

import backend.Kwote.enums.BeforeAfter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Entity
@Table(name="PortFolioImages")
@Accessors(chain = true, fluent = true)
@NoArgsConstructor
@Getter
@Setter
public class PortFolioImageEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer imageId;
    private String imageName;
    private String type;
    private BeforeAfter beforeAfter;
    @ManyToOne
    @JoinColumn (name = "Company")
    private CompanyEntity companyEntity;

    @Lob
    @Column(columnDefinition="MEDIUMBLOB")
    private byte[] imageData;
}
