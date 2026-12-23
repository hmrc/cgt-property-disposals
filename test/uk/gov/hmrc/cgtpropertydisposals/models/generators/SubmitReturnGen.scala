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
import org.scalacheck
import org.scalacheck.Gen.option
import uk.gov.hmrc.cgtpropertydisposals.models.generators.CompleteReturnsGen.completeReturnGen
import uk.gov.hmrc.cgtpropertydisposals.models.generators.ReturnsGen.amendReturnDataGen
import uk.gov.hmrc.cgtpropertydisposals.models.Email
import uk.gov.hmrc.cgtpropertydisposals.models.returns.CompleteReturn.{CompleteMultipleDisposalsReturn, CompleteMultipleIndirectDisposalReturn, CompleteSingleDisposalReturn, CompleteSingleIndirectDisposalReturn, CompleteSingleMixedUseDisposalReturn}
import uk.gov.hmrc.cgtpropertydisposals.models.returns.RepresenteeAnswers.CompleteRepresenteeAnswers
import uk.gov.hmrc.cgtpropertydisposals.models.returns.{CompleteReturn, SubmitReturnRequest, SubmitReturnResponse, SubmitReturnWrapper}

object SubmitReturnGen extends GenUtils {
  given submitReturnRequestGen: Gen[SubmitReturnRequest] =
    for {
      submitReq       <- gen[SubmitReturnRequest]
      email           <- EmailGen.emailGen
      completeReturn  <- completeReturnGen
      address         <- AddressGen.addressGen
      amendReturnData <- option(amendReturnDataGen)
    } yield submitReq.copy(
      completeReturn = completeReturn,
      subscribedDetails = submitReq.subscribedDetails.copy(address = address, emailAddress = email),
      amendReturnData = amendReturnData
    )

  given submitReturnWrapperGen: Gen[SubmitReturnWrapper] = for {
    id          <- Gen.uuid.map(_.toString)
    request     <- submitReturnRequestGen
    lastUpdated <- Arbitrary.arbitrary[java.time.Instant]
  } yield SubmitReturnWrapper(id, request, lastUpdated)

  given submitReturnResponseGen: Gen[SubmitReturnResponse] = gen[SubmitReturnResponse]
}
