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

import io.github.martinhh.derived.scalacheck.{anyGivenArbitrary, deriveArbitraryShallow}
import org.scalacheck.{Arbitrary, Gen}
import uk.gov.hmrc.cgtpropertydisposals.models.returns.CalculatedTaxDue.NonGainCalculatedTaxDue
import uk.gov.hmrc.cgtpropertydisposals.models.returns.CompleteReturn.{CompleteMultipleDisposalsReturn, CompleteMultipleIndirectDisposalReturn, CompleteSingleIndirectDisposalReturn, CompleteSingleMixedUseDisposalReturn}
import uk.gov.hmrc.cgtpropertydisposals.models.returns.MixedUsePropertyDetailsAnswers.CompleteMixedUsePropertyDetailsAnswers

object LowerPriorityReturnsGen extends GenUtils {
  given nonGainCalculatedTaxDueGen: Gen[NonGainCalculatedTaxDue] = gen[NonGainCalculatedTaxDue]

  given Arbitrary[CompleteMultipleDisposalsReturn]                              = deriveArbitraryShallow
  given completeMultipleDisposalReturnGen: Gen[CompleteMultipleDisposalsReturn] =
    summon[Arbitrary[CompleteMultipleDisposalsReturn]].arbitrary

  given Arbitrary[CompleteSingleIndirectDisposalReturn]                                    = deriveArbitraryShallow
  given completeSingleIndirectDisposalReturnGen: Gen[CompleteSingleIndirectDisposalReturn] =
    summon[Arbitrary[CompleteSingleIndirectDisposalReturn]].arbitrary

  given Arbitrary[CompleteMultipleIndirectDisposalReturn]                                      = deriveArbitraryShallow
  given completeMultipleIndirectDisposalReturnGen: Gen[CompleteMultipleIndirectDisposalReturn] =
    summon[Arbitrary[CompleteMultipleIndirectDisposalReturn]].arbitrary

  given Arbitrary[CompleteSingleMixedUseDisposalReturn]                                    = deriveArbitraryShallow
  given completeSingleMixedUseDisposalReturnGen: Gen[CompleteSingleMixedUseDisposalReturn] =
    summon[Arbitrary[CompleteSingleMixedUseDisposalReturn]].arbitrary

  given Arbitrary[CompleteMixedUsePropertyDetailsAnswers]                               = deriveArbitraryShallow
  given completeMixedUsePropertyDetailsGen: Gen[CompleteMixedUsePropertyDetailsAnswers] =
    summon[Arbitrary[CompleteMixedUsePropertyDetailsAnswers]].arbitrary

}
