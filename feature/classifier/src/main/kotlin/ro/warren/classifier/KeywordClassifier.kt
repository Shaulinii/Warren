package ro.warren.classifier

import ro.warren.model.Classification
import ro.warren.model.Classifier
import ro.warren.model.ContentItem

/**
 * Clasifică o postare după cuvinte cheie și hashtag-uri, în română și engleză.
 * Rulează doar pe telefonul copilului.
 *
 * TODO: listele de cuvinte pe categorii (Lexicon) și regulile de severitate.
 */
class KeywordClassifier : Classifier {
    override fun classify(item: ContentItem): Classification = Classification.EMPTY
}
