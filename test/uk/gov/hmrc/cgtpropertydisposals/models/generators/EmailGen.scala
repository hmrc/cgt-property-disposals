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

object EmailGen extends GenUtils {

  given emailGen: Gen[Email] =
    for {
      local  <- Gen.choose(1, 20).flatMap(n => Gen.listOfN(n, Gen.alphaLowerChar).map(_.mkString))
      domain <- Gen.choose(1, 20).flatMap(n => Gen.listOfN(n, Gen.alphaLowerChar).map(_.mkString))
    } yield Email(s"$local@$domain.com")
}
