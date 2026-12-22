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
import uk.gov.hmrc.cgtpropertydisposals.models.Email
import uk.gov.hmrc.cgtpropertydisposals.models.returns.CompleteReturn.{CompleteMultipleDisposalsReturn, CompleteMultipleIndirectDisposalReturn, CompleteSingleDisposalReturn, CompleteSingleIndirectDisposalReturn, CompleteSingleMixedUseDisposalReturn}
import uk.gov.hmrc.cgtpropertydisposals.models.returns.RepresenteeAnswers.CompleteRepresenteeAnswers
import uk.gov.hmrc.cgtpropertydisposals.models.returns.{CompleteReturn, SubmitReturnRequest, SubmitReturnResponse, SubmitReturnWrapper}

object SubmitReturnGen extends GenUtils {

  private def filteredEmail(
    completeRepresenteeAnswers: CompleteRepresenteeAnswers,
    email: Email
  ): CompleteRepresenteeAnswers =
    completeRepresenteeAnswers.copy(contactDetails =
      completeRepresenteeAnswers.contactDetails.copy(emailAddress = email)
    )

  private def fixCompleteReturn(completeReturn: CompleteReturn, email: Email, n: Int): CompleteReturn =
    completeReturn match {
      case completeMultipleDisposalsReturn: CompleteMultipleDisposalsReturn               =>
        completeMultipleDisposalsReturn.copy(
          triageAnswers = completeMultipleDisposalsReturn.triageAnswers.copy(numberOfProperties = n),
          representeeAnswers = completeMultipleDisposalsReturn.representeeAnswers.map(filteredEmail(_, email))
        )
      case completeMultipleIndirectDisposalReturn: CompleteMultipleIndirectDisposalReturn =>
        completeMultipleIndirectDisposalReturn.copy(
          triageAnswers = completeMultipleIndirectDisposalReturn.triageAnswers.copy(numberOfProperties = n),
          representeeAnswers = completeMultipleIndirectDisposalReturn.representeeAnswers.map(filteredEmail(_, email))
        )
      case completeSingleDisposalReturn: CompleteSingleDisposalReturn                     =>
        completeSingleDisposalReturn.copy(representeeAnswers =
          completeSingleDisposalReturn.representeeAnswers.map(filteredEmail(_, email))
        )
      case completeSingleIndirectDisposalReturn: CompleteSingleIndirectDisposalReturn     =>
        completeSingleIndirectDisposalReturn.copy(representeeAnswers =
          completeSingleIndirectDisposalReturn.representeeAnswers.map(filteredEmail(_, email))
        )
      case completeSingleMixedUseDisposalReturn: CompleteSingleMixedUseDisposalReturn     =>
        completeSingleMixedUseDisposalReturn.copy(representeeAnswers =
          completeSingleMixedUseDisposalReturn.representeeAnswers.map(filteredEmail(_, email))
        )
    }

  given submitReturnRequestGen: Gen[SubmitReturnRequest] =
    for {
      submitReturnRequest <- gen[SubmitReturnRequest]
      email               <- EmailGen.emailGen
      n                   <- Gen.choose(1, 999)
    } yield submitReturnRequest.copy(
      subscribedDetails = submitReturnRequest.subscribedDetails.copy(emailAddress = email),
      completeReturn = fixCompleteReturn(submitReturnRequest.completeReturn, email, n),
      amendReturnData = submitReturnRequest.amendReturnData.map { amendReturnData =>
        amendReturnData.copy(
          originalReturn = amendReturnData.originalReturn.copy(
            completeReturn = fixCompleteReturn(amendReturnData.originalReturn.completeReturn, email, n)
          )
        )
      }
    )

  given submitReturnWrapperGen: Gen[SubmitReturnWrapper] = for {
    id          <- Gen.uuid.map(_.toString)
    request     <- submitReturnRequestGen
    lastUpdated <- Arbitrary.arbitrary[java.time.Instant]
  } yield SubmitReturnWrapper(id, request, lastUpdated)

  given submitReturnResponseGen: Gen[SubmitReturnResponse] = gen[SubmitReturnResponse]
}
