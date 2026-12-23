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

import io.github.martinhh.derived.scalacheck.anyGivenArbitrary
import org.scalacheck.Gen.option
import org.scalacheck.{Arbitrary, Gen}
import uk.gov.hmrc.cgtpropertydisposals.models.returns.CalculatedTaxDue.NonGainCalculatedTaxDue
import uk.gov.hmrc.cgtpropertydisposals.models.returns.CompleteReturn.{CompleteMultipleDisposalsReturn, CompleteMultipleIndirectDisposalReturn, CompleteSingleIndirectDisposalReturn, CompleteSingleMixedUseDisposalReturn}
import uk.gov.hmrc.cgtpropertydisposals.models.returns.MixedUsePropertyDetailsAnswers.CompleteMixedUsePropertyDetailsAnswers
import uk.gov.hmrc.cgtpropertydisposals.models.address.Address
import uk.gov.hmrc.cgtpropertydisposals.models.generators.ReturnsGen.completeRepresenteeAnswersGen
import uk.gov.hmrc.cgtpropertydisposals.models.returns.RepresenteeAnswers.CompleteRepresenteeAnswers

object LowerPriorityReturnsGen extends GenUtils {
  given nonGainCalculatedTaxDueGen: Gen[NonGainCalculatedTaxDue] = gen[NonGainCalculatedTaxDue]

  given completeMultipleDisposalsReturnGen: Gen[CompleteMultipleDisposalsReturn] =
    for {
      complete       <- gen[CompleteMultipleDisposalsReturn]
      num            <- Gen.choose(1, 999)
      country        <- AddressGen.countryGen
      exampleAddress <- AddressGen.ukAddressGen
      representeeAns <- option(completeRepresenteeAnswersGen)
    } yield complete.copy(
      triageAnswers = complete.triageAnswers.copy(countryOfResidence = country, numberOfProperties = num),
      examplePropertyDetailsAnswers = complete.examplePropertyDetailsAnswers.copy(address = exampleAddress),
      representeeAnswers = representeeAns
    )

  given completeSingleIndirectDisposalReturnGen: Gen[CompleteSingleIndirectDisposalReturn] =
    for {
      complete       <- gen[CompleteSingleIndirectDisposalReturn]
      country        <- AddressGen.countryGen
      companyAddress <- AddressGen.addressGen
      representeeAns <- option(completeRepresenteeAnswersGen)
    } yield complete.copy(
      triageAnswers = complete.triageAnswers.copy(countryOfResidence = country),
      companyAddress = companyAddress,
      representeeAnswers = representeeAns
    )

  given completeMultipleIndirectDisposalReturnGen: Gen[CompleteMultipleIndirectDisposalReturn] =
    for {
      complete       <- gen[CompleteMultipleIndirectDisposalReturn]
      num            <- Gen.choose(1, 999)
      country        <- AddressGen.countryGen
      exampleAddress <- AddressGen.addressGen
      representeeAns <- option(completeRepresenteeAnswersGen)
    } yield complete.copy(
      triageAnswers = complete.triageAnswers.copy(countryOfResidence = country, numberOfProperties = num),
      exampleCompanyDetailsAnswers = complete.exampleCompanyDetailsAnswers.copy(address = exampleAddress),
      representeeAnswers = representeeAns
    )

  given completeSingleMixedUseDisposalReturnGen: Gen[CompleteSingleMixedUseDisposalReturn] = for {
    complete       <- gen[CompleteSingleMixedUseDisposalReturn]
    country        <- AddressGen.countryGen
    representeeAns <- option(completeRepresenteeAnswersGen)
  } yield complete.copy(
    triageAnswers = complete.triageAnswers.copy(countryOfResidence = country),
    representeeAnswers = representeeAns
  )
  given completeMixedUsePropertyDetailsGen: Gen[CompleteMixedUsePropertyDetailsAnswers]    = for {
    complete <- gen[CompleteMixedUsePropertyDetailsAnswers]
    address  <- AddressGen.ukAddressGen
  } yield complete.copy(address = address)

}
