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

import io.github.martinhh.derived.scalacheck.given
import org.scalacheck.Gen
import uk.gov.hmrc.cgtpropertydisposals.models.Email
import uk.gov.hmrc.cgtpropertydisposals.models.generators.DraftReturnGen.gen
import uk.gov.hmrc.cgtpropertydisposals.models.returns.*
import uk.gov.hmrc.cgtpropertydisposals.models.returns.RepresenteeAnswers.{CompleteRepresenteeAnswers, IncompleteRepresenteeAnswers}

object DraftReturnGen extends LowerPriorityDraftReturnGen {

  given singleDisposalDraftReturnGen: Gen[DraftSingleDisposalReturn] =
    for {
      draftSingleDisposalReturn <- gen[DraftSingleDisposalReturn]
      email                     <- EmailGen.emailGen
    } yield draftSingleDisposalReturn.copy(representeeAnswers =
      draftSingleDisposalReturn.representeeAnswers.map(fixRepresentee(_, email))
    )

  given draftReturnGen: Gen[DraftReturn] = Gen.oneOf(
    singleDisposalDraftReturnGen,
    singleIndirectDisposalDraftReturnGen,
    singleMixedUseDraftReturnGen,
    multipleDisposalDraftReturnGen,
    multipleIndirectDisposalDraftReturnGen
  )
}

trait LowerPriorityDraftReturnGen extends GenUtils {

  given multipleDisposalDraftReturnGen: Gen[DraftMultipleDisposalsReturn] =
    for {
      draftMultipleDisposalsReturn <- gen[DraftMultipleDisposalsReturn]
      email                        <- EmailGen.emailGen
    } yield draftMultipleDisposalsReturn.copy(representeeAnswers =
      draftMultipleDisposalsReturn.representeeAnswers.map(fixRepresentee(_, email))
    )

  given multipleIndirectDisposalDraftReturnGen: Gen[DraftMultipleIndirectDisposalsReturn] =
    for {
      draftMultipleIndirectDisposalsReturn <- gen[DraftMultipleIndirectDisposalsReturn]
      email                                <- EmailGen.emailGen
    } yield draftMultipleIndirectDisposalsReturn.copy(representeeAnswers =
      draftMultipleIndirectDisposalsReturn.representeeAnswers.map(fixRepresentee(_, email))
    )

  given singleIndirectDisposalDraftReturnGen: Gen[DraftSingleIndirectDisposalReturn] =
    for {
      draftSingleIndirectDisposalReturn <- gen[DraftSingleIndirectDisposalReturn]
      email                             <- EmailGen.emailGen
    } yield draftSingleIndirectDisposalReturn.copy(representeeAnswers =
      draftSingleIndirectDisposalReturn.representeeAnswers.map(fixRepresentee(_, email))
    )

  given singleMixedUseDraftReturnGen: Gen[DraftSingleMixedUseDisposalReturn] =
    for {
      draftSingleMixedUseDisposalReturn <- gen[DraftSingleMixedUseDisposalReturn]
      email                             <- EmailGen.emailGen
    } yield draftSingleMixedUseDisposalReturn.copy(representeeAnswers =
      draftSingleMixedUseDisposalReturn.representeeAnswers.map(fixRepresentee(_, email))
    )
}

protected def fixRepresentee(representeeAnswers: RepresenteeAnswers, email: Email): RepresenteeAnswers =
  representeeAnswers match {
    case completeRepresenteeAnswers: CompleteRepresenteeAnswers     =>
      completeRepresenteeAnswers.copy(contactDetails =
        completeRepresenteeAnswers.contactDetails.copy(emailAddress = email)
      )
    case incompleteRepresenteeAnswers: IncompleteRepresenteeAnswers =>
      incompleteRepresenteeAnswers.copy(contactDetails =
        incompleteRepresenteeAnswers.contactDetails.map(_.copy(emailAddress = email))
      )
  }
