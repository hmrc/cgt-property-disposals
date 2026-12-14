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
import org.scalacheck.Gen.{const, option}
import uk.gov.hmrc.cgtpropertydisposals.models.generators.AddressGen.given
import uk.gov.hmrc.cgtpropertydisposals.models.onboarding.bpr.BusinessPartnerRecordRequest.IndividualBusinessPartnerRecordRequest
import uk.gov.hmrc.cgtpropertydisposals.models.onboarding.bpr.{BusinessPartnerRecord, BusinessPartnerRecordRequest}

object BusinessPartnerRecordGen extends GenUtils:
  given bprGen: Gen[BusinessPartnerRecord] = for {
    bpr <- gen[BusinessPartnerRecord]
    a   <- option(addressGen)
  } yield bpr.copy(address = a)

  given bprRequestGen: Gen[BusinessPartnerRecordRequest] = gen[BusinessPartnerRecordRequest]

  given individualBprRequestGen: Gen[IndividualBusinessPartnerRecordRequest] =
    gen[IndividualBusinessPartnerRecordRequest]
