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
import uk.gov.hmrc.cgtpropertydisposals.models.address.{Address, Country}
import org.scalacheck.Gen.{const, option}
import uk.gov.hmrc.cgtpropertydisposals.models.generators.DraftReturnGen.gen
import uk.gov.hmrc.cgtpropertydisposals.models.generators.Generators.given
import uk.gov.hmrc.cgtpropertydisposals.models.returns.*
import uk.gov.hmrc.cgtpropertydisposals.models.returns.MultipleDisposalsTriageAnswers.{CompleteMultipleDisposalsTriageAnswers, IncompleteMultipleDisposalsTriageAnswers}
import uk.gov.hmrc.cgtpropertydisposals.models.returns.RepresenteeAnswers.{CompleteRepresenteeAnswers, IncompleteRepresenteeAnswers}
import uk.gov.hmrc.cgtpropertydisposals.models.returns.SingleDisposalTriageAnswers.{CompleteSingleDisposalTriageAnswers, IncompleteSingleDisposalTriageAnswers}

object DraftReturnGen extends LowerPriorityDraftReturnGen {

  given singleDisposalDraftReturnGen: Gen[DraftSingleDisposalReturn] =
    for {
      draftSingleDisposalReturn <- gen[DraftSingleDisposalReturn]
      ukAddress                 <- option(AddressGen.ukAddressGen)
      address                   <- AddressGen.addressGen
      country                   <- countryGen
      triageAnswer              <-
        draftSingleDisposalReturn.triageAnswers.map(FixGenToPassValidation.fixSingleDisposalTriageAnswers(_, country))
    } yield draftSingleDisposalReturn.copy(
      triageAnswers = triageAnswer,
      representeeAnswers =
        draftSingleDisposalReturn.representeeAnswers.map(FixGenToPassValidation.fixRepresentee(_, address)),
      propertyAddress = ukAddress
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

  given multipleDisposalDraftReturnGen: Gen[DraftMultipleDisposalsReturn]                 =
    for {
      draft        <- gen[DraftMultipleDisposalsReturn]
      address      <- AddressGen.addressGen
      country      <- countryGen
      triageAnswer <- draft.triageAnswers.map(FixGenToPassValidation.fixMultipleDisposalTriageAnswers(_, country))
    } yield draft.copy(
      triageAnswers = triageAnswer,
      representeeAnswers = draft.representeeAnswers.map(FixGenToPassValidation.fixRepresentee(_, address))
    )
  given multipleIndirectDisposalDraftReturnGen: Gen[DraftMultipleIndirectDisposalsReturn] =
    for {
      draft        <- gen[DraftMultipleIndirectDisposalsReturn]
      address      <- AddressGen.addressGen
      country      <- countryGen
      triageAnswer <- draft.triageAnswers.map(FixGenToPassValidation.fixMultipleDisposalTriageAnswers(_, country))
    } yield draft.copy(
      triageAnswers = triageAnswer,
      representeeAnswers = draft.representeeAnswers.map(FixGenToPassValidation.fixRepresentee(_, address))
    )

  given singleIndirectDisposalDraftReturnGen: Gen[DraftSingleIndirectDisposalReturn] = for {
    draftSingleDisposalReturn <- gen[DraftSingleIndirectDisposalReturn]
    companyAddress            <- option(AddressGen.addressGen)
    address                   <- AddressGen.addressGen
    country                   <- countryGen
    triageAnswer              <-
      draftSingleDisposalReturn.triageAnswers.map(FixGenToPassValidation.fixSingleDisposalTriageAnswers(_, country))
  } yield draftSingleDisposalReturn.copy(
    triageAnswers = triageAnswer,
    representeeAnswers =
      draftSingleDisposalReturn.representeeAnswers.map(FixGenToPassValidation.fixRepresentee(_, address)),
    companyAddress = companyAddress
  )
  given singleMixedUseDraftReturnGen: Gen[DraftSingleMixedUseDisposalReturn]         = for {
    draftSingle  <- gen[DraftSingleMixedUseDisposalReturn]
    address      <- AddressGen.addressGen
    country      <- countryGen
    triageAnswer <- draftSingle.triageAnswers.map(FixGenToPassValidation.fixSingleDisposalTriageAnswers(_, country))
  } yield draftSingle.copy(
    triageAnswers = triageAnswer,
    representeeAnswers = draftSingle.representeeAnswers.map(FixGenToPassValidation.fixRepresentee(_, address))
  )

}

object FixGenToPassValidation {

  def fixSingleDisposalTriageAnswers(
    triageAnswers: SingleDisposalTriageAnswers,
    country: Country
  ): SingleDisposalTriageAnswers =
    triageAnswers match {
      case incompleteSingleDisposalTriageAnswers: IncompleteSingleDisposalTriageAnswers =>
        incompleteSingleDisposalTriageAnswers.copy(countryOfResidence = Some(country))
      case completeSingleDisposalTriageAnswers: CompleteSingleDisposalTriageAnswers     =>
        completeSingleDisposalTriageAnswers.copy(countryOfResidence = country)
    }

  def fixMultipleDisposalTriageAnswers(
    triageAnswers: MultipleDisposalsTriageAnswers,
    country: Country
  ): MultipleDisposalsTriageAnswers =
    triageAnswers match {
      case incomplete: IncompleteMultipleDisposalsTriageAnswers =>
        incomplete.copy(countryOfResidence = Some(country))
      case complete: CompleteMultipleDisposalsTriageAnswers     =>
        complete.copy(countryOfResidence = country)
    }

  def fixRepresentee(representeeAnswers: RepresenteeAnswers, a: Address): RepresenteeAnswers =
    representeeAnswers match {
      case completeRepresenteeAnswers: CompleteRepresenteeAnswers     =>
        completeRepresenteeAnswers.copy(contactDetails = completeRepresenteeAnswers.contactDetails.copy(address = a))
      case incompleteRepresenteeAnswers: IncompleteRepresenteeAnswers =>
        incompleteRepresenteeAnswers.copy(contactDetails =
          incompleteRepresenteeAnswers.contactDetails.map(_.copy(address = a))
        )
    }
}
