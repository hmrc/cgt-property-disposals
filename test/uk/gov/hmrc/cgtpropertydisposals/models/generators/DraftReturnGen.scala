/*
 * Copyright 2025 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.cgtpropertydisposals.models.generators

import org.scalacheck.{Arbitrary, Gen}
import io.github.martinhh.derived.scalacheck.{deriveArbitraryShallow, given}
import org.scalacheck.Gen.{const, option}
import uk.gov.hmrc.cgtpropertydisposals.models.address.Country
import uk.gov.hmrc.cgtpropertydisposals.models.generators.CompleteReturnsGen.{completeSingleDisposalTriageAnswersGen, incompleteSingleDisposalTriageAnswersGen}
import uk.gov.hmrc.cgtpropertydisposals.models.generators.DraftReturnGen.gen
import uk.gov.hmrc.cgtpropertydisposals.models.generators.Generators.given
import uk.gov.hmrc.cgtpropertydisposals.models.returns.*
import uk.gov.hmrc.cgtpropertydisposals.models.returns.SingleDisposalTriageAnswers.{CompleteSingleDisposalTriageAnswers, IncompleteSingleDisposalTriageAnswers}

object DraftReturnGen extends LowerPriorityDraftReturnGen {

  given singleDisposalDraftReturnGen: Gen[DraftSingleDisposalReturn] =
    for {
      draftSingleDisposalReturn <- gen[DraftSingleDisposalReturn]
      address                   <- option(AddressGen.ukAddressGen)
      country                   <- countryGen
    } yield draftSingleDisposalReturn.copy(
      triageAnswers = draftSingleDisposalReturn.triageAnswers.map(fixSingleDisposalTriageAnswers(_, country)),
      propertyAddress = address
    )

  given draftReturnGen: Gen[DraftReturn] = Gen.oneOf(
    singleDisposalDraftReturnGen,
    singleIndirectDisposalDraftReturnGen,
    singleMixedUseDraftReturnGen,
    multipleDisposalDraftReturnGen,
    multipleIndirectDisposalDraftReturnGen
  )

  protected def fixSingleDisposalTriageAnswers(
    triageAnswers: SingleDisposalTriageAnswers,
    country: Country
  ): SingleDisposalTriageAnswers =
    triageAnswers match {
      case incompleteSingleDisposalTriageAnswers: IncompleteSingleDisposalTriageAnswers =>
        incompleteSingleDisposalTriageAnswers.copy(countryOfResidence = Some(country))
      case completeSingleDisposalTriageAnswers: CompleteSingleDisposalTriageAnswers     =>
        completeSingleDisposalTriageAnswers.copy(countryOfResidence = country)
    }
}

trait LowerPriorityDraftReturnGen extends GenUtils {

  given multipleDisposalDraftReturnGen: Gen[DraftMultipleDisposalsReturn] = gen[DraftMultipleDisposalsReturn]

  given multipleIndirectDisposalDraftReturnGen: Gen[DraftMultipleIndirectDisposalsReturn] =
    gen[DraftMultipleIndirectDisposalsReturn]

  given singleIndirectDisposalDraftReturnGen: Gen[DraftSingleIndirectDisposalReturn] =
    gen[DraftSingleIndirectDisposalReturn]

  given singleMixedUseDraftReturnGen: Gen[DraftSingleMixedUseDisposalReturn] =
    gen[DraftSingleMixedUseDisposalReturn]

    // Medthod to fix the address for 2 different case classes here

}
