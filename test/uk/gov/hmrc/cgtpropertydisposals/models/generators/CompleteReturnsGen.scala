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
import io.github.martinhh.derived.scalacheck.given
import uk.gov.hmrc.cgtpropertydisposals.models.address.Address.UkAddress
import uk.gov.hmrc.cgtpropertydisposals.models.address.Country
import uk.gov.hmrc.cgtpropertydisposals.models.generators.Generators.countryGen
import uk.gov.hmrc.cgtpropertydisposals.models.generators.AddressGen.given
import uk.gov.hmrc.cgtpropertydisposals.models.generators.LowerPriorityReturnsGen.{completeMultipleDisposalsReturnGen, completeMultipleIndirectDisposalReturnGen, completeSingleIndirectDisposalReturnGen, completeSingleMixedUseDisposalReturnGen}
import uk.gov.hmrc.cgtpropertydisposals.models.generators.ReturnsGen.completeRepresenteeAnswersGen
import uk.gov.hmrc.cgtpropertydisposals.models.returns.AcquisitionDetailsAnswers.CompleteAcquisitionDetailsAnswers
import uk.gov.hmrc.cgtpropertydisposals.models.returns.CompleteReturn
import uk.gov.hmrc.cgtpropertydisposals.models.returns.CompleteReturn.CompleteSingleDisposalReturn
import uk.gov.hmrc.cgtpropertydisposals.models.returns.DisposalDetailsAnswers.CompleteDisposalDetailsAnswers
import uk.gov.hmrc.cgtpropertydisposals.models.returns.SingleDisposalTriageAnswers.{CompleteSingleDisposalTriageAnswers, IncompleteSingleDisposalTriageAnswers}
import uk.gov.hmrc.cgtpropertydisposals.models.returns.MultipleDisposalsTriageAnswers.CompleteMultipleDisposalsTriageAnswers
import uk.gov.hmrc.cgtpropertydisposals.models.returns.ExamplePropertyDetailsAnswers.CompleteExamplePropertyDetailsAnswers
import uk.gov.hmrc.cgtpropertydisposals.models.returns.ExemptionAndLossesAnswers.CompleteExemptionAndLossesAnswers
import uk.gov.hmrc.cgtpropertydisposals.models.returns.YearToDateLiabilityAnswers.CalculatedYTDAnswers.CompleteCalculatedYTDAnswers
import uk.gov.hmrc.cgtpropertydisposals.models.returns.YearToDateLiabilityAnswers.NonCalculatedYTDAnswers.CompleteNonCalculatedYTDAnswers

object CompleteReturnsGen extends GenUtils {

  given completeReturnGen: Gen[CompleteReturn] =
    Gen.oneOf(
      completeSingleDisposalReturnGen,
      completeSingleIndirectDisposalReturnGen,
      completeMultipleDisposalsReturnGen,
      completeMultipleIndirectDisposalReturnGen,
      completeSingleMixedUseDisposalReturnGen
    )

  given completeSingleDisposalReturnGen: Gen[CompleteSingleDisposalReturn] = for {
    completeSingleDisposalReturn <- gen[CompleteSingleDisposalReturn]
    country                      <- countryGen
    ukAddress                    <- AddressGen.ukAddressGen
    representeeAns               <- Gen.option(completeRepresenteeAnswersGen)
  } yield completeSingleDisposalReturn.copy(
    triageAnswers = completeSingleDisposalReturn.triageAnswers.copy(countryOfResidence = country),
    propertyAddress = ukAddress,
    representeeAnswers = representeeAns
  )

  given completeSingleDisposalTriageAnswersGen: Gen[CompleteSingleDisposalTriageAnswers] =
    for {
      completeSingleDisposalTriageAnswers <- gen[CompleteSingleDisposalTriageAnswers]
      c                                   <- countryGen
    } yield completeSingleDisposalTriageAnswers.copy(countryOfResidence = c)

  given incompleteSingleDisposalTriageAnswersGen: Gen[IncompleteSingleDisposalTriageAnswers] =
    for {
      incompleteSingleDisposalTriageAnswers <- gen[IncompleteSingleDisposalTriageAnswers]
      c                                     <- Gen.option(countryGen)
    } yield incompleteSingleDisposalTriageAnswers.copy(countryOfResidence = c)

  given completeMultipleDisposalsTriageAnswersGen: Gen[CompleteMultipleDisposalsTriageAnswers] =
    for {
      completeMultipleDisposalsTriageAnswers <- gen[CompleteMultipleDisposalsTriageAnswers]
      c                                      <- countryGen
    } yield completeMultipleDisposalsTriageAnswers.copy(countryOfResidence = c)

  given completeExamplePropertyDetailsAnswersGen: Gen[CompleteExamplePropertyDetailsAnswers] =
    for {
      completeExamplePropertyDetailsAnswers <- gen[CompleteExamplePropertyDetailsAnswers]
      ukAddress                             <- ukAddressGen
    } yield completeExamplePropertyDetailsAnswers.copy(address = ukAddress)

  given completeDisposalDetailsAnswersGen: Gen[CompleteDisposalDetailsAnswers] =
    gen[CompleteDisposalDetailsAnswers]

  given completeCalculatedYearToDateLiabilityAnswersGen: Gen[CompleteCalculatedYTDAnswers] =
    gen[CompleteCalculatedYTDAnswers]

  given completeNonCalculatedYearToDateLiabilityAnswersGen: Gen[CompleteNonCalculatedYTDAnswers] =
    gen[CompleteNonCalculatedYTDAnswers]

  given completeAcquisitionDetailsAnswersGen: Gen[CompleteAcquisitionDetailsAnswers] =
    gen[CompleteAcquisitionDetailsAnswers]

  given completeExemptionAndLossesAnswersGen: Gen[CompleteExemptionAndLossesAnswers] =
    gen[CompleteExemptionAndLossesAnswers]

}
